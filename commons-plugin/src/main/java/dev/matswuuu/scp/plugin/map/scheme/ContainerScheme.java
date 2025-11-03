package dev.matswuuu.scp.plugin.map.scheme;

import dev.matswuuu.scp.plugin.map.annotation.StructureType;
import dev.matswuuu.scp.plugin.map.structure.ContainerStructure;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.springframework.validation.annotation.Validated;

@StructureType(ContainerStructure.class)
@Validated
@Jacksonized
@SuperBuilder
public class ContainerScheme extends MapScheme {

    public static final String TYPE = "container";

    @Override
    public String getObjectType() {
        return TYPE;
    }

}
