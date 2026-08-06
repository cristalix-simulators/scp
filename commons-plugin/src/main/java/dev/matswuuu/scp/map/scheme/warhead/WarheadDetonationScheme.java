package dev.matswuuu.scp.map.scheme.warhead;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.scheme.MapScheme;
import dev.matswuuu.scp.map.structure.warhead.WarheadDetonationStructure;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@StructureType(WarheadDetonationStructure.class)
@Getter
@Setter
public class WarheadDetonationScheme extends MapScheme {

    public static final String TYPE = "warhead-detonation";

    @NotNull
    private WarheadScreen screen;

    @Override
    public String getObjectType() {
        return TYPE;
    }

}
