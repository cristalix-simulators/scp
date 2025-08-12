package dev.matswuuu.scp.lobby.target;

import dev.matswuuu.scp.lobby.target.configuration.TargetEntityProperties;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.wada.zone.ZoneInitializer;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.healthdisplay.data.HealthDisplay;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TargetEntityService {

    Map<Integer, TargetEntityProperties> targetEntityMap = new HashMap<>();
    GameWorldService gameWorldService;
    ZoneInitializer zoneInitializer;

    public void spawnTarget(TargetEntityProperties entityProperties) {
        var location = gameWorldService.getUniquePointLocation(entityProperties.getPointLocation());
        var entityType = entityProperties.getEntityType();

        var targetEntity = (LivingEntity) location.getWorld().spawnEntity(location, entityType);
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

        zoneInitializer.init(entityProperties.getZone());
    }

    public boolean isTrackingEntity(Entity entity) {
        return targetEntityMap.containsKey(entity.getEntityId());
    }

}
