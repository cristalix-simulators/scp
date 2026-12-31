package dev.matswuuu.scp.role.scp.scp343;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP343Manager implements PlayerGameLifecycle {

    private static final String SCP_343 = "scp-343";

    ConfigSupplier<SCP343Properties> scp343Config;

    @Override
    public void initialize(GameSCPArena arena) {
        var uuids = arena.getSCPPlayers().stream()
                .filter(scpPlayer -> scpPlayer.getRole().getName().equals(SCP_343))
                .map(SCPSessionPlayer::getId)
                .collect(Collectors.toSet());
        arena.getContext().every(scp343Config.get().getUpdateIntervalTicks(), _ -> healPlayers(uuids));
    }

    public void healPlayers(Set<UUID> uuids) {
        var props = scp343Config.get();
        for (var playerId : uuids) {
            var player = Bukkit.getPlayer(playerId);
            if (player == null) continue;
            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            var scpLocation = scpPlayer.getPlayer().getLocation();
            var players = GameUtil.getNearbyHumans(scpLocation, props.getRadius());

            for (var nearby : players) {
                var nearbyPlayer = nearby.<SCPSessionPlayer>getBungeePlayer();
                nearbyPlayer.setHealth(nearbyPlayer.getHealth() + props.getHeal());
            }
        }
    }

}
