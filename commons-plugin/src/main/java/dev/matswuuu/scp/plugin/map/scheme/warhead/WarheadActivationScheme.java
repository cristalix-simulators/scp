package dev.matswuuu.scp.plugin.map.scheme.warhead;

import dev.matswuuu.scp.plugin.map.annotation.StructureType;
import dev.matswuuu.scp.plugin.map.scheme.MapScheme;
import dev.matswuuu.scp.plugin.map.structure.warhead.WarheadActivationStructure;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.springframework.validation.annotation.Validated;

@StructureType(WarheadActivationStructure.class)
@Validated
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WarheadActivationScheme extends MapScheme {

    public static final String TYPE = "warhead-activation";

    @NotNull
    WarheadScreen screen;

    @Override
    public String getObjectType() {
        return TYPE;
    }

}

