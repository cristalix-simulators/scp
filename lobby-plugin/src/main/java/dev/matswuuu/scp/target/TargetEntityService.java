package dev.matswuuu.scp.target;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.target.configuration.TargetEntityConfig;
import dev.matswuuu.scp.target.configuration.TargetEntityProperties;
import dev.matswuuu.scp.util.NBTUtils;
import dev.matswuuu.world.BaseWorld;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

public class TargetEntityService {

    private final Map<Integer, TargetEntityProperties> targetEntityMap = new HashMap<>();
    private final BaseWorld map;

    public TargetEntityService(BaseWorld map,
                               ConfigSupplier<TargetEntityConfig> targetEntityConfig) {
        this.map = map;
        init(targetEntityConfig.get());
    }

    private void init(TargetEntityConfig targetEntityConfig) {
        for (var target : targetEntityConfig.getEntities()) {
            spawnTarget(target);
        }
    }

    public void spawnTarget(TargetEntityProperties entityProperties) {
        var point = map.requirePoint(entityProperties.getLocation());
        Location location = point.getAdjustedLocation();
        var entityType = entityProperties.getEntityType();

        var targetEntity = (LivingEntity) point.getWorld().spawnEntity(location, entityType);
        targetEntity.setGravity(false);
        targetEntity.setAI(false);
        targetEntity.setCollidable(false);
        targetEntity.setSilent(true);
        targetEntity.setCustomNameVisible(true);
        targetEntity.setCustomName(entityProperties.getName());

        var attribute = targetEntity.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        var maxHealth = entityProperties.getMaxHealth();
        attribute.setBaseValue(maxHealth);
        targetEntity.setHealth(maxHealth);

        NBTUtils.setBoolean(targetEntity, "target", true);
        targetEntityMap.put(targetEntity.getEntityId(), entityProperties);
    }

    public boolean isTrackingEntity(Entity entity) {
        return targetEntityMap.containsKey(entity.getEntityId());
    }

}
