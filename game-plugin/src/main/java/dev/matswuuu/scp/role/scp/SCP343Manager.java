package dev.matswuuu.scp.role.scp;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import ru.cristalix.core.event.EventContext;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SCP343Manager implements PlayerGameLifecycle {

    private static final String SCP_343 = "scp-343";
    private static final int RADIUS = 6;
    private static final int HEAL = 3;

    Set<UUID> players = new HashSet<>();

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.every(20, _ -> healPlayers());
    }

    public void healPlayers() {
        for (var playerId : players) {
            var scpPlayer = Bukkit.getPlayer(playerId).<SCPSessionPlayer>getBungeePlayer();
            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, RADIUS);

            for (var player : players) {
                var nearbyPlayer = player.<SCPSessionPlayer>getBungeePlayer();
                nearbyPlayer.setHealth(nearbyPlayer.getHealth() + HEAL);
            }
        }
    }

    @Override
    public void initialize(GameSCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getSCPPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(SCP_343)) {
                players.add(scpPlayer.getId());
            }
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        players.removeAll(arena.getPlayersIds());
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        players.remove(player.getId());
    }

}
