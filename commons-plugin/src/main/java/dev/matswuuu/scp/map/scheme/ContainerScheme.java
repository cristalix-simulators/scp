package dev.matswuuu.scp.map.scheme;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.ContainerStructure;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@StructureType(ContainerStructure.class)
@Jacksonized
@SuperBuilder
public class ContainerScheme extends MapScheme {

    public static final String TYPE = "container";

    @Override
    public String getObjectType() {
        return TYPE;
    }

}
