package dev.matswuuu.scp.lobby.plugin.target;

import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

import java.util.Collection;
import java.util.HashSet;

@Service
public class TargetEntityService {

    private static final int MAX_HEALTH = 10_000_000;

    Collection<Location> trackingEntities = new HashSet<>();

    public void spawnTarget(Location location) {
        var targetEntity = (LivingEntity) location.getWorld().spawnEntity(location, EntityType.IRON_GOLEM);
        targetEntity.setGravity(false);
        targetEntity.setSilent(true);
        targetEntity.setCustomNameVisible(true);
        var attribute = targetEntity.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        attribute.setBaseValue(MAX_HEALTH);
        targetEntity.setHealth(MAX_HEALTH);
//        e.setCustomName();
    }

}
