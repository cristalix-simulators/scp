package dev.matswuuu.scp.plugin.role.configuration;

import dev.matswuuu.sprukkit.configuration.bukkit.ItemStackProperties;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryItemProperties extends ItemStackProperties {

    int limit;

}
