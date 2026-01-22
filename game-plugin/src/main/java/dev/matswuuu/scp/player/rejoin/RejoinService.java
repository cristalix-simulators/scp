package dev.matswuuu.scp.player.rejoin;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.player.packet.PlayerCanRejoinPackage;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import ru.cristalix.core.multiarena.ArenaController;
import ru.cristalix.core.network.ISocketClient;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@EnableConfigurationProperties(RejoinProperties.class)
@Service
public class RejoinService {

    private final ISocketClient socketClient;
    private final RejoinProperties rejoinProperties;

    private final Cache<UUID, SCPSessionPlayer> waitingPlayers;

    public RejoinService(ISocketClient socketClient,
                         RejoinProperties rejoinProperties) {
        this.socketClient = socketClient;
        this.rejoinProperties = rejoinProperties;

        this.waitingPlayers = CacheBuilder.newBuilder()
                .expireAfterWrite(rejoinProperties.getRejoinTime().toMillis(), TimeUnit.MILLISECONDS)
                .build();
    }

    public void sendRejoin(SCPSessionPlayer scpPlayer) {
        var arena = scpPlayer.getArena();
        if (arena.isEnded()) return;

        var arenaId = arena.getId();
        var playerId = scpPlayer.getId();
        waitingPlayers.put(playerId, scpPlayer);

        var time = System.currentTimeMillis() + rejoinProperties.getRejoinTime().toMillis();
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
