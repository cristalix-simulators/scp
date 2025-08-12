package dev.matswuuu.scp.game.role.scp;

import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.PlayerGameLifecycle;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SCP343Manager implements PlayerGameLifecycle {

    private static final String SCP_343 = "scp-343";
    private static final int RADIUS = 6;
    private static final int HEAL = 3;

    Set<UUID> players = new HashSet<>();

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void healPlayers() {
        for (var playerId : players) {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(playerId);
            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, RADIUS);

            for (var player : players) {
                var nearbyPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
                nearbyPlayer.setHealth(nearbyPlayer.getHealth() + HEAL);
            }
        }
    }

    @Override
    public void initialize(SCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(SCP_343)) {
                players.add(scpPlayer.getId());
            }
        }
    }

    @Override
    public void stop(SCPArena arena) {
        players.removeAll(arena.getPlayersIds());
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, SCPArena arena) {
        players.remove(player.getId());
    }

}
