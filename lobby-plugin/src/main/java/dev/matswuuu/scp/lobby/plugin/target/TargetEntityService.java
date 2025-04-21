package dev.matswuuu.scp.lobby.plugin.target;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.scp.lobby.plugin.target.configuration.TargetEntityProperties;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.GenericAttributes;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.spigotmc.SpigotConfig;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.healthdisplay.IHealthDisplayModule;
import ru.cristalix.wada.util.V3;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TargetEntityService {

    Map<Integer, TargetEntityProperties> targetEntityMap = new HashMap<>();
    GameWorldService gameWorldService;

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
    }

    public boolean isTrackingEntity(Entity entity) {
        return targetEntityMap.containsKey(entity.getEntityId());
    }

}
