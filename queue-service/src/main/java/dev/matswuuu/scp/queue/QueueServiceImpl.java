package dev.matswuuu.scp.queue;

import dev.matswuuu.scp.App;
import dev.matswuuu.multiarena.data.queue.QueueData;
import dev.matswuuu.multiarena.data.queue.QueueProperties;
import dev.matswuuu.multiarena.event.arena.ArenaCreatePacket;
import dev.matswuuu.multiarena.event.queue.PlayersJoinQueueEvent;
import dev.matswuuu.multiarena.event.queue.PlayersLeaveQueueEvent;
import dev.matswuuu.multiarena.event.queue.QueuesUpdateEvent;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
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

    private static final long CREATION_TIMEOUT_MS = 30_000L;

    private final Map<String, QueueData> queueMap = new HashMap<>();
    private final Map<String, Long> creatingArenas = new HashMap<>();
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
        socketClient.addListener(PlayersJoinQueueEvent.class, (_, packet) -> {
            var updatedQueues = addPlayers(packet.getQueueId(), packet.getQueueProperties(), packet.getPlayers());
            socketClient.write(App.NAMESPACE,
                    new QueuesUpdateEvent(updatedQueues, QueuesUpdateEvent.Action.JOIN));
        });
        socketClient.addListener(PlayersLeaveQueueEvent.class, (_, packet) -> {
            var updatedQueues = removePlayers(packet.getPlayers());
            socketClient.write(App.NAMESPACE,
                    new QueuesUpdateEvent(updatedQueues, QueuesUpdateEvent.Action.LEAVE));
        });
    }

    private Map<String, String> getTransferMetadata(UUID id) {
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
        var arenaKey = arenaName + ":" + arenaType;

        var arenas = arenaService.getArenas(arenaName).get(5, TimeUnit.SECONDS);
        arenas.stream()
                .filter(arena -> arena.getStatus() == ArenaStatus.WAITING_PLAYERS)
                .filter(arena -> arena.getInfo().getType().equals(arenaType))
                .filter(arena -> arena.getCurrentPlayers() + players.size() <= arena.getInfo().getMaxPlayers())
                .findFirst()
                .ifPresentOrElse(
                        arena -> {
                            creatingArenas.remove(arenaKey);
                            var realmId = arena.getRealmId();
                            log.info("Sending players {} to existing not started game with realm {}", players, realmId);
                            players.forEach((playerId, playerMetadata) -> {
                                var metadata = new HashMap<>(getTransferMetadata(arena.getId()));
                                if (playerMetadata != null) {
                                    metadata.putAll(playerMetadata);
                                }
                                transferService.transfer(playerId, realmId, metadata);
                            });
                        },
                        () -> {
                            var usable = arenas.stream().anyMatch(arena ->
                                    arena.getInfo().getType().equals(arenaType)
                                            && (arena.getStatus() == ArenaStatus.STARTED
                                            || (arena.getStatus() == ArenaStatus.WAITING_PLAYERS && arena.getCurrentPlayers() > 0)));
                            if (usable) creatingArenas.remove(arenaKey);

                            var sentAt = creatingArenas.get(arenaKey);
                            var inProgress = sentAt != null
                                    && System.currentTimeMillis() - sentAt < CREATION_TIMEOUT_MS;
                            if (!inProgress) creatingArenas.remove(arenaKey);

                            var queue = queueMap.computeIfAbsent(queueId, k -> new QueueData(queueId, queueProperties));
                            var waitingPlayers = queue.getPlayers();
                            var playersCount = Math.clamp(queueProperties.maxPlayers() - waitingPlayers.size(), 0, players.size());
                            var joiningPlayers = new ArrayList<>(ids).subList(0, playersCount);
                            waitingPlayers.addAll(joiningPlayers);
                            for (var id : joiningPlayers) {
                                var metadata = players.get(id);
                                if (metadata != null) queue.getPlayerMetadata().put(id, metadata);
                            }

                            if (inProgress) {
                                log.info("Arena creation for {} is in progress, keeping players {} waiting", arenaKey, waitingPlayers);
                                updatedQueues.add(queue);
                            } else if (waitingPlayers.size() >= queueProperties.initPlayers()) {
                                log.info("Starting game with arena name {}, type {}, players {}", arenaName, arenaType, players);
                                creatingArenas.put(arenaKey, System.currentTimeMillis());
                                socketClient.write(App.NAMESPACE, new ArenaCreatePacket(arenaName, arenaType, waitingPlayers, queue.getPlayerMetadata()));
                                queueMap.remove(queueId);
                                socketClient.write(App.NAMESPACE,
                                        new QueuesUpdateEvent(List.of(new QueueData(queueId, queueProperties)), QueuesUpdateEvent.Action.LEAVE));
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
                queue.getPlayerMetadata().keySet().removeAll(players);
                updatedQueues.add(queue);
            }
            if (waitingPlayers.isEmpty()) {
                iterator.remove();
            }
        }

        return updatedQueues;
    }

}
