package dev.matswuuu.scp.plugin.item.configuration;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@Data
public abstract class ItemDefinition {

    String name;
    String localizedName;
    @Builder.Default
    boolean canBeDropped = true;
    Class<?> itemClass;
    int maxAmount;

}
