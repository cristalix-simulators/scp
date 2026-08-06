package dev.matswuuu.sprukkit.multiarena;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.multiarena.data.arena.ArenaProperties;
import dev.matswuuu.multiarena.data.queue.QueueData;
import dev.matswuuu.multiarena.event.arena.ArenaCreatePacket;
import dev.matswuuu.sprukkit.multiarena.arena.configuration.MultiArenaConfig;
import dev.matswuuu.scp.queue.QueueServiceImpl;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.multiarena.IMultiArenaService;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.IRealmService;

public class ArenaService {

    private final ConfigSupplier<MultiArenaConfig> arenaConfig;

    public ArenaService(ISocketClient socketClient,
                        IRealmService realmService,
                        IMultiArenaService multiArenaService,
                        ConfigSupplier<MultiArenaConfig> arenaConfig) {
        this.arenaConfig = arenaConfig;

        socketClient.registerCapability(
                Capability.builder()
                        .className(ArenaCreatePacket.class.getName())
                        .notification(true)
                        .namespace(QueueServiceImpl.NAMESPACE)
                        .build()
        );
        socketClient.addListener(ArenaCreatePacket.class, (realmId, packet) -> {
            var name = packet.getName();
            var type = packet.getType();
            var players = packet.getPlayers();
            var playerMetadata = packet.getPlayerMetadata();
            var arenaProperties = arenaConfig.get().getTags().get(name).get(type);
            var arenaInfo = arenaProperties.getArenaInfo();

            var settings = arenaInfo.getSettings();
            var realm = realmService.getCurrentRealmInfo().getRealmId().getRealmName();
            settings.addProperty("lobby-realm", realm);
            settings.add("playerMetadata", GlobalSerializers.toJsonTree(playerMetadata));

            multiArenaService.createArenaRequest(arenaInfo, players);
        });
    }

    public ArenaProperties getArenaData(String name, String type) {
        return arenaConfig.get().getTags().get(name).get(type);
    }

    public ArenaProperties getArenaData(QueueData queueData) {
        var queueProperties = queueData.getQueueProperties();
        return getArenaData(queueProperties.arenaName(), queueProperties.arenaType());
    }

}
