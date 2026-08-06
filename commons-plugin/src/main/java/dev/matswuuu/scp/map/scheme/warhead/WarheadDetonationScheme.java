package dev.matswuuu.scp.map.scheme.warhead;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.scheme.MapScheme;
import dev.matswuuu.scp.map.structure.warhead.WarheadDetonationStructure;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@StructureType(WarheadDetonationStructure.class)
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WarheadDetonationScheme extends MapScheme {

    public static final String TYPE = "warhead-detonation";

    @NotNull
    WarheadScreen screen;

    @Override
    public String getObjectType() {
        return TYPE;
    }

}
