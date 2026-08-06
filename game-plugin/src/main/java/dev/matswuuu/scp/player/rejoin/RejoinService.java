package dev.matswuuu.scp.player.rejoin;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.player.packet.PlayerCanRejoinPackage;
import ru.cristalix.core.network.ISocketClient;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class RejoinService {

    private final ISocketClient socketClient;
    private final ConfigSupplier<MapConfig> mapConfig;

    private final Cache<UUID, SCPSessionPlayer> waitingPlayers;

    public RejoinService(ISocketClient socketClient,
                         ConfigSupplier<MapConfig> mapConfig) {
        this.socketClient = socketClient;
        this.mapConfig = mapConfig;

        this.waitingPlayers = CacheBuilder.newBuilder()
                .expireAfterWrite(mapConfig.get().getRejoin().getRejoinTime().toMillis(), TimeUnit.MILLISECONDS)
                .build();
    }

    public void sendRejoin(SCPSessionPlayer scpPlayer) {
        var arena = scpPlayer.getArena();
        if (arena.isEnded()) return;

        var arenaId = arena.getId();
        var playerId = scpPlayer.getId();
        waitingPlayers.put(playerId, scpPlayer);

        var time = System.currentTimeMillis() + mapConfig.get().getRejoin().getRejoinTime().toMillis();
        var packet = new PlayerCanRejoinPackage(arenaId, playerId, time);
        socketClient.write(packet);
    }

    public SCPSessionPlayer rejoin(UUID playerId) {
        var scpPlayer = waitingPlayers.getIfPresent(playerId);
        if (scpPlayer == null) return null;
        waitingPlayers.invalidate(playerId);

        return scpPlayer;
    }

    public void cancelRejoin(UUID playerId) {
        waitingPlayers.invalidate(playerId);
    }

}
