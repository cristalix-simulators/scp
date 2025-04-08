package dev.matswuuu.scp.lobby.plugin.util;

import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.function.Predicate;

@UtilityClass
public class EntityUtil {

    public Collection<Entity> getNearbyEntities(Location location,
                                                double radius,
                                                Predicate<Entity> predicate) {
        return location.getNearbyEntities(radius, radius, radius).stream()
                .filter(predicate)
                .filter(entity -> (entity instanceof Player player && player.getGameMode() != GameMode.SPECTATOR) ||
                        NBTUtils.hasKey(entity, "target"))
                .toList();
    }

    public Collection<Entity> getNearbyEntities(Location location, double radius) {
        return getNearbyEntities(location, radius, _ -> true);
    }

}
