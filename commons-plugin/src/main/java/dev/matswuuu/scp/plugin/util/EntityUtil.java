package dev.matswuuu.scp.plugin.util;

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

    @SuppressWarnings("unchecked")
    public <T extends Entity> Collection<T> getNearbyEntities(Location location,
                                                              double radius,
                                                              Predicate<Entity> predicate) {
        return location.getNearbyEntities(radius, radius, radius).stream()
                .filter(predicate)
                .filter(entity ->
                        (entity instanceof Player player && player.getGameMode() != GameMode.SPECTATOR) ||
                        NBTUtils.getBoolean(entity, "target"))
                .map(entity -> (T) entity)
                .toList();
    }

    public <T extends Entity> Collection<T> getNearbyEntities(Location location, double radius) {
        return getNearbyEntities(location, radius, e -> true);
    }

}
