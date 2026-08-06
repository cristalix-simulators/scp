package dev.matswuuu.scp.map.scheme.warhead;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.scheme.MapScheme;
import dev.matswuuu.scp.map.structure.warhead.WarheadActivationStructure;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@StructureType(WarheadActivationStructure.class)
@Getter
@Setter
public class WarheadActivationScheme extends MapScheme {

    public static final String TYPE = "warhead-activation";

    @NotNull
    private WarheadScreen screen;

    @Override
    public String getObjectType() {
        return TYPE;
    }

}

