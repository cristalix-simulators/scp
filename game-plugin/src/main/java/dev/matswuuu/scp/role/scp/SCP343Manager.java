package dev.matswuuu.scp.role.scp;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SCP343Manager implements PlayerGameLifecycle {

    private static final String SCP_343 = "scp-343";
    private static final int RADIUS = 6;
    private static final int HEAL = 3;

    @Override
    public void initialize(GameSCPArena arena) {
        var uuids = arena.getSCPPlayers().stream()
                .filter(scpPlayer -> scpPlayer.getRole().getName().equals(SCP_343))
                .map(SCPSessionPlayer::getId)
                .collect(Collectors.toSet());
        arena.getContext().every(20, _ -> healPlayers(uuids));
    }

    public void healPlayers(Set<UUID> uuids) {
        for (var playerId : uuids) {
            var player = Bukkit.getPlayer(playerId);
            if (player == null) continue;
            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, RADIUS);

            for (var nearby : players) {
                var nearbyPlayer = nearby.<SCPSessionPlayer>getBungeePlayer();
                nearbyPlayer.setHealth(nearbyPlayer.getHealth() + HEAL);
            }
        }
    }

}
