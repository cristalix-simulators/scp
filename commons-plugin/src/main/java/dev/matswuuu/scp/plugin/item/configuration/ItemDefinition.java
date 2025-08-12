package dev.matswuuu.scp.plugin.item.configuration;

import dev.matswuuu.scp.item.ItemGroup;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.springframework.validation.annotation.Validated;

@Validated
@SuperBuilder
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@Data
public abstract class ItemDefinition {

    String name;
    String localizedName;
    @NotNull
    ItemGroup group;
    @Builder.Default
    boolean canBeDropped = true;
    Class<?> itemClass;
    int maxAmount;

}
