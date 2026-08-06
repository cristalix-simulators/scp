package dev.matswuuu.scp.role.configuration;

import dev.matswuuu.config.bukkit.itemstack.ItemStackProperties;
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
