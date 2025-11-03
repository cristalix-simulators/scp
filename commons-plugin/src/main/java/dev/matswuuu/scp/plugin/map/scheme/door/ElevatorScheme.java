package dev.matswuuu.scp.plugin.map.scheme.door;

import dev.matswuuu.scp.plugin.map.WorldObject;
import dev.matswuuu.scp.plugin.map.annotation.StructureType;
import dev.matswuuu.scp.plugin.map.structure.door.ElevatorStructure;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

@StructureType(ElevatorStructure.class)
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ElevatorScheme extends AbstractDoorScheme {

    public static final String TYPE = "elevator";

    @NotNull
    Vector platformPos1;
    @NotNull
    Vector platformPos2;
    @NotNull
    Button callButton;
    @NotNull
    Button controlButton;

    @Override
    public String getObjectType() {
        return TYPE;
    }

    public static class Button extends WorldObject {

        public Button(Vector pos, BlockFace face) {
            super(pos, face);
        }

    }

}
