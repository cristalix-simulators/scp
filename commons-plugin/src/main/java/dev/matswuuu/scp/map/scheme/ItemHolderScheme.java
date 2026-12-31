package dev.matswuuu.scp.map.scheme;

import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.ItemHolderStructure;

@StructureType(ItemHolderStructure.class)
public class ItemHolderScheme extends MapScheme {

    public static final String TYPE = "item-holder";

    @Override
    public String getObjectType() {
        return TYPE;
    }

}
