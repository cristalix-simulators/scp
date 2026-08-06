package dev.matswuuu.scp.queue;

import dev.matswuuu.scp.App;
import dev.matswuuu.sprukkit.multiarena.data.queue.QueueData;
import dev.matswuuu.sprukkit.multiarena.data.queue.QueueProperties;
import dev.matswuuu.sprukkit.multiarena.event.arena.ArenaCreatePacket;
import dev.matswuuu.sprukkit.multiarena.event.queue.PlayersJoinQueueEvent;
import dev.matswuuu.sprukkit.multiarena.event.queue.PlayersLeaveQueueEvent;
import dev.matswuuu.sprukkit.multiarena.event.queue.QueuesUpdateEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import ru.cristalix.core.multiarena.ArenaInfo;
import ru.cristalix.core.multiarena.ArenaStatus;
import ru.cristalix.core.multiarena.IMultiArenaService;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.transfer.ITransferService;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
public class QueueServiceImpl implements QueueService {

    private final Map<String, QueueData> queueMap = new HashMap<>();
    private final ISocketClient socketClient;
    private final IRealmService realmService;
    private final ITransferService transferService;
    private final IMultiArenaService arenaService;

    public QueueServiceImpl(ISocketClient socketClient,
                            IRealmService realmService,
                            ITransferService transferService,
                            IMultiArenaService arenaService) {
        this.socketClient = socketClient;
        this.realmService = realmService;
        this.transferService = transferService;
        this.arenaService = arenaService;
    }

    public void init() {
        realmService.forceUpdate();

        socketClient.registerCapability(
                Capability.builder()
                        .className(PlayersJoinQueueEvent.class.getName())
                        .notification(true)
                        .namespace(App.NAMESPACE)
                        .build()
        );
        socketClient.registerCapability(
                Capability.builder()
                        .className(PlayersLeaveQueueEvent.class.getName())
                        .notification(true)
                        .namespace(App.NAMESPACE)
                        .build()
        );
        socketClient.addListener(PlayersJoinQueueEvent.class, (realmId, packet) -> {
            var updatedQueues = addPlayers(
                    packet.getQueueId(), packet.getQueueProperties(), packet.getPlayers());
            socketClient.write(App.NAMESPACE,
                    new QueuesUpdateEvent(updatedQueues, QueuesUpdateEvent.Action.JOIN));
        });
        socketClient.addListener(PlayersLeaveQueueEvent.class, (realmId, packet) -> {
            var updatedQueues = removePlayers(packet.getPlayers());
            socketClient.write(App.NAMESPACE,
                    new QueuesUpdateEvent(updatedQueues, QueuesUpdateEvent.Action.LEAVE));
        });
    }

    private Map<String, String> getTransferMetadata(UUID id, ArenaInfo arenaInfo) {
        var metadata = new HashMap<String, String>();
        metadata.put("arenaId", id.toString());
        return metadata;
    }

    @SneakyThrows
    @NotNull
    @Override
    public Collection<QueueData> addPlayers(String queueId,
                                            QueueProperties queueProperties,
                                            Map<UUID, Map<String, String>> players) {
        var ids = players.keySet();
        var updatedQueues = removePlayers(ids);
        var arenaName = queueProperties.arenaName();
        var arenaType = queueProperties.arenaType();

        arenaService.getArenas(arenaName).get(5, TimeUnit.SECONDS).stream()
                .filter(arena -> arena.getStatus() == ArenaStatus.WAITING_PLAYERS)
                .filter(arena -> arena.getInfo().getType().equals(arenaType))
                .filter(arena -> arena.getCurrentPlayers() + players.size() <= arena.getInfo().getMaxPlayers())
                .findFirst()
                .ifPresentOrElse(
                        arena -> {
                            var realmId = arena.getRealmId();
                            log.info("Sending players {} to existing not started game with realm {}", players, realmId);
                            transferService.transferBatch(
                                    ids,
                                    realmId,
                                    getTransferMetadata(arena.getId(), arena.getInfo()),
                                    players
                            );
                        },
                        () -> {
                            var queue = queueMap.computeIfAbsent(queueId, k -> new QueueData(queueId, queueProperties));
                            var waitingPlayers = queue.getPlayers();
                            var playersCount = Math.min(queueProperties.maxPlayers() - waitingPlayers.size(), players.size());
                            var joiningPlayers = new ArrayList<>(ids).subList(0, playersCount);
                            waitingPlayers.addAll(joiningPlayers);

                            if (waitingPlayers.size() >= queueProperties.initPlayers()) {
                                log.info("Starting game with arena name {}, type {}, players {}", arenaName, arenaType, players);
                                socketClient.write(App.NAMESPACE, new ArenaCreatePacket(arenaName, arenaType, waitingPlayers, players));
                                queueMap.remove(queueId);
                            } else {
                                log.info("Players {} joined queue name: {}, type: {}", waitingPlayers, arenaName, arenaType);
                                updatedQueues.add(queue);
                            }
                        }
                );

        return updatedQueues;
    }

    @NotNull
    @Override
    public Collection<QueueData> removePlayers(Collection<UUID> players) {
        log.info("Removing players {} from queues", players);
        var updatedQueues = new HashSet<QueueData>();

        var iterator = queueMap.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            var queue = entry.getValue();
            var waitingPlayers = queue.getPlayers();
            if (waitingPlayers.removeAll(players)) {
                updatedQueues.add(queue);
            }
            if (waitingPlayers.isEmpty()) {
                iterator.remove();
            }
        }

        return updatedQueues;
    }

}
