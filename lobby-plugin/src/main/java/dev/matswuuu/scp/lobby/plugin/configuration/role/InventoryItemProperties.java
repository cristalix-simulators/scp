package dev.matswuuu.scp.lobby.plugin.configuration.role;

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
