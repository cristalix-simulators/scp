package dev.matswuuu.scp.lobby.target.configuration;

import dev.matswuuu.sprukkit.wada.zone.ZoneProperties;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.EntityType;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TargetEntityProperties {

    String pointLocation;
    EntityType entityType;
    String name;
    int maxHealth;
    ZoneProperties zone;

}
