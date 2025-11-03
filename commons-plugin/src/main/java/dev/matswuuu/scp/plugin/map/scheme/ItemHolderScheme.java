package dev.matswuuu.scp.plugin.map.scheme;

import dev.matswuuu.scp.plugin.map.annotation.StructureType;
import dev.matswuuu.scp.plugin.map.structure.ItemHolderStructure;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.springframework.validation.annotation.Validated;

@StructureType(ItemHolderStructure.class)
@Validated
@Jacksonized
@SuperBuilder
public class ItemHolderScheme extends MapScheme {

    public static final String TYPE = "item-holder";

    @Override
    public String getObjectType() {
        return TYPE;
    }

}
