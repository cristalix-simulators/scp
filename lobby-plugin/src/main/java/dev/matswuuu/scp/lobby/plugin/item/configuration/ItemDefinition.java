package dev.matswuuu.scp.lobby.plugin.item.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@Data
public abstract class ItemDefinition {

    String name;
    Class<?> itemClass;
    int maxAmount;

}
