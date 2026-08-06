package dev.matswuuu.sprukkit.wada.npc.configuration;

import dev.matswuuu.sprukkit.configuration.bukkit.ItemStackProperties;
import dev.matswuuu.sprukkit.wada.WorldObjectProperties;
import gg.cristalix.wada.component.flexiblenpc.data.NpcState;
import gg.cristalix.wada.math.V3;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.springframework.util.SystemPropertyUtils;
import org.springframework.validation.annotation.Validated;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Validated
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class FlexibleNpcProperties extends WorldObjectProperties {

    @NotBlank
    String pointLocation;
    String name = "";
    EntityType entityType = EntityType.PLAYER;
    String skin;
    String cape;
    boolean lookAtPlayer;
    int lookAtPlayerDistance = 16;
    UUID[] personalization = new UUID[0];
    NpcState state = NpcState.STAND;
    double viewDistance = -1;
    String modelResourcePath = "";
    String modelAnimationId = "";
    Vector entityScale = new Vector(-1, -1, -1);
    Map<EquipmentSlot, ItemStackProperties> equipment = Map.of();
    boolean shouldHideInsteadOfRemove;

    public String getPointLocation() {
        return SystemPropertyUtils.resolvePlaceholders(pointLocation);
    }

    public Map<EquipmentSlot, ItemStack> getEquipment() {
        return equipment.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getItemStack()));
    }

    public V3 getEntityScaleData() {
        return new V3(entityScale.getX(), entityScale.getY(), entityScale.getZ());
    }

}
