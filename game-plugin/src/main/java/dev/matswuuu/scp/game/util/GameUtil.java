package dev.matswuuu.scp.game.util;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.experimental.UtilityClass;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashSet;
import java.util.function.Predicate;

@UtilityClass
public class GameUtil {

    public static final String MTF = "MTF";
    public static final String CHAOS = "chaos";
    public static final String SCP = "SCP";

    public boolean isHuman(SCPPlayer scpPlayer) {
        var playerRole = scpPlayer.getRole().getGroup();
        return playerRole.equals(MTF) || playerRole.equals(CHAOS);
    }

    public Collection<Player> getNearbyPlayers(Location location, double radius, Predicate<SCPSessionPlayer> predicate) {
        var world = location.getWorld();
        return world.getNearbyEntitiesByType(Player.class, location, radius, radius, radius, entity -> {
            if (entity.getGameMode() == GameMode.SPECTATOR) return false;

            var nearbyPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(entity.getUniqueId());
            return nearbyPlayer != null && predicate.test(nearbyPlayer);
        });
    }

    public Collection<Player> getNearbyHumans(Location location, double radius, Predicate<SCPSessionPlayer> predicate) {
        return getNearbyPlayers(location, radius, scpPlayer -> isHuman(scpPlayer) && predicate.test(scpPlayer));
    }

    public Collection<Player> getNearbyHumans(Location location, double radius) {
        return getNearbyHumans(location, radius, _ -> true);
    }

    public Collection<SCPSessionPlayer> getPlayersInCone(SCPArena arena, Player source,
                                                         double angle, double radius) {
        var sourceId = source.getUniqueId();
        var sourceLocation = source.getLocation();
        var squaredRadius = radius * radius;

        var players = new HashSet<SCPSessionPlayer>();
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            if (scpPlayer.getId().equals(sourceId)) continue;
            var player = scpPlayer.getPlayer();
            if (player.getLocation().distanceSquared(sourceLocation) > squaredRadius) continue;
            if (!player.hasLineOfSight(source)) continue;

            var target = sourceLocation.toVector();
            var start = player.getEyeLocation().getDirection().normalize();
            var vector = target.subtract(player.getLocation().toVector()).normalize();
            if (Math.toDegrees(vector.angle(start)) > angle) continue;

            players.add(scpPlayer);
        }
        return players;
    }

}
