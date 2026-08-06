package dev.matswuuu.scp.map.scheme;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.ContainerStructure;

@StructureType(ContainerStructure.class)
public class ContainerScheme extends MapScheme {

    public static final String TYPE = "container";

    @Override
    public String getObjectType() {
        return TYPE;
    }

}
