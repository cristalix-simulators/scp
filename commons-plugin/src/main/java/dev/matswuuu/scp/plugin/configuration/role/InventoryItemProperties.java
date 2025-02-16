package dev.matswuuu.scp.plugin.configuration.role;

import dev.matswuuu.sprukkit.library.configuration.bukkit.ItemStackProperties;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryItemProperties extends ItemStackProperties {

    int limit;

}
