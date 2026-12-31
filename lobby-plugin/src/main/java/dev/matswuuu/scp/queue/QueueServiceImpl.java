package dev.matswuuu.scp.queue;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.multiarena.data.arena.ArenaProperties;
import dev.matswuuu.multiarena.data.queue.QueueData;
import dev.matswuuu.multiarena.data.queue.QueueProperties;
import dev.matswuuu.multiarena.event.queue.PlayersJoinQueueEvent;
import dev.matswuuu.multiarena.event.queue.PlayersLeaveQueueEvent;
import dev.matswuuu.multiarena.event.queue.QueuesUpdateEvent;
import dev.matswuuu.scp.util.I18nUtils;
import dev.matswuuu.multiarena.arena.configuration.MultiArenaConfig;
import dev.matswuuu.scp.queue.event.PlayerJoinQueueEvent;
import dev.matswuuu.scp.queue.event.PlayerLeaveQueueEvent;
import dev.matswuuu.scp.queue.ban.QueueBanService;
import dev.matswuuu.scp.queue.hud.QueueHudService;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.party.IPartyService;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
public class QueueServiceImpl implements QueueService {

    public static final String NAMESPACE = System.getenv("SCP_NAMESPACE");

    private final Table<String, String, QueueData> activeQueues = HashBasedTable.create();
    private final QueueBanService queueBanService;
    private final IPartyService partyService;
    private final QueueHudService queueBannerService;
    private final ISocketClient socketClient;
    private final ConfigSupplier<MultiArenaConfig> arenaConfig;

    private double total;
    private final Function<ArenaProperties, QueueProperties> queuePropertiesProvider = arenaProperties -> {
        int initPlayers;
        if (arenaProperties.getType().contains("TEST")) {
            initPlayers = arenaProperties.getInitPlayers();
        } else {
            var min = arenaProperties.getMinPlayers();
            var max = arenaProperties.getMaxPlayers();
            var percent = total / (total + 1_500);
            // easeInOutQuad
            var scale = percent < 0.5 ? 2 * percent * percent : 1 - Math.pow(-2 * percent + 2, 2) / 2;
            initPlayers = (int) (min + (max - min) * scale);
        }

        return new QueueProperties(
                arenaProperties.getName(),
                arenaProperties.getType(),
                arenaProperties.getMinPlayers(),
                arenaProperties.getMaxPlayers(),
                initPlayers
        );
    };


    public QueueServiceImpl(QueueBanService queueBanService,
                            IPartyService partyService,
                            QueueHudService queueHudService,
                            ISocketClient socketClient,
                            ConfigSupplier<MultiArenaConfig> arenaConfig) {
        this.queueBanService = queueBanService;
        this.partyService = partyService;
        this.queueBannerService = queueHudService;
        this.socketClient = socketClient;
        this.arenaConfig = arenaConfig;
        init();
    }

    public void updateTotalOnline() {
        IRealmService realmService = IRealmService.get();
        realmService.fillRealmMap().thenAccept(_ ->
                total = realmService.getRealms().stream()
                        .mapToInt(RealmInfo::getCurrentPlayers)
                        .sum() / 2D
        );
    }

    public void init() {
        socketClient.registerCapability(
                Capability.builder()
                        .className(QueuesUpdateEvent.class.getName())
                        .notification(true)
                        .namespace(NAMESPACE)
                        .build()
        );
        socketClient.addListener(QueuesUpdateEvent.class, (_, packet) -> {
            if (packet.getAction() == QueuesUpdateEvent.Action.JOIN) {
                for (var queueData : packet.getQueues()) {
                    var properties = queueData.getQueueProperties();
                    var arenaName = properties.arenaName();
                    var arenaType = properties.arenaType();
                    activeQueues.put(arenaName, arenaType, queueData);
                    queueBannerService.sendHud(queueData);
                }
            } else {
                var updatedQueues = packet.getQueues();

                for (var queueData : updatedQueues) {
                    var properties = queueData.getQueueProperties();
                    var name = properties.arenaName();
                    var type = properties.arenaType();
                    if (queueData.getPlayers().isEmpty()) {
                        activeQueues.remove(name, type);
                    } else {
                        activeQueues.put(name, type, queueData);
                    }

                    queueBannerService.removeHud(queueData.getPlayers());

                    for (var id : queueData.getPlayers()) {
                        var player = Bukkit.getPlayer(id);
                        if (player != null) new PlayerLeaveQueueEvent(player, queueData).callEvent();
                    }
                }
            }
        });
    }

    private CompletableFuture<Collection<UUID>> getPlayers(UUID playerId, boolean withParty) {
        if (withParty) {
            return partyService.getPartyByMember(playerId).thenCompose(optional -> {
                if (optional.isPresent()) {
                    var party = optional.get();
                    if (party.getLeader().equals(playerId)) {
                        return CompletableFuture.completedFuture(party.getMembers());
                    }
                }

                return CompletableFuture.completedFuture(List.of(playerId));
            });
        } else {
            return CompletableFuture.completedFuture(List.of(playerId));
        }
    }

    @Override
    public void joinQueue(UUID playerId, String name, String type, boolean party) {
        getPlayers(playerId, party)
                .thenAccept(players -> {
                    players = players.stream()
                            .filter(id -> Bukkit.getPlayer(id) != null && Bukkit.getPlayer(id).isOnline())
                            .toList();
                    var allowedPlayers = queueBanService.filterPlayers(players);

                    for (var bannedPlayer : players) {
                        if (allowedPlayers.contains(bannedPlayer)) continue;
                        var message = queueBanService.getUnbanMessage(playerId);
                        I18nUtils.sendTranslatableMessage(bannedPlayer, message);
                    }

                    var playerData = new HashMap<UUID, Map<String, String>>();
                    var iterator = allowedPlayers.iterator();
                    while (iterator.hasNext()) {
                        var id = iterator.next();
                        var player = Bukkit.getPlayer(id);
                        if (player == null) {
                            iterator.remove();
                            continue;
                        }

                        var event = new PlayerJoinQueueEvent(player, name, type);
                        event.callEvent();
                        if (event.isCancelled()) {
                            iterator.remove();
                            continue;
                        }

                        playerData.put(id, event.getTransferMetadata());
                    }

                    var arenaProperties = this.arenaConfig.get().getTags().get(name).get(type);
                    var event = PlayersJoinQueueEvent.builder()
                            .queueId("%s-%s".formatted(name, type))
                            .queueProperties(queuePropertiesProvider.apply(arenaProperties))
                            .players(playerData)
                            .build();
                    socketClient.write(NAMESPACE, event);
                }).exceptionally(e -> {
                    log.error("Exception while joining queue. Player: {}, name: {}, type: {}", playerId, name, type, e);
                    return null;
                });
    }

    @Override
    public void leaveQueue(UUID playerId, boolean party) {
        getPlayers(playerId, party).thenAccept(players -> {
            var event = PlayersLeaveQueueEvent.builder()
                    .players(players)
                    .build();
            socketClient.write(NAMESPACE, event);
        }).exceptionally(e -> {
            log.error("Exception while quiting queue", e);
            return null;
        });
    }

    @Override
    public Collection<QueueData> getQueueList(String name, String type) {
        return activeQueues.cellSet().stream()
                .filter(cell -> cell.getRowKey().equals(name) && cell.getColumnKey().equals(type))
                .map(Table.Cell::getValue)
                .collect(Collectors.toSet());
    }

}
