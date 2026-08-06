package dev.matswuuu.scp.map.scheme.door;

import dev.matswuuu.scp.map.WorldObject;
import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.door.ElevatorStructure;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

@StructureType(ElevatorStructure.class)
@Getter
@Setter
public class ElevatorScheme extends AbstractDoorScheme {

    public static final String TYPE = "elevator";

    @NotNull
    private Vector platformPos1;
    @NotNull
    private Vector platformPos2;
    @NotNull
    private Button callButton;
    @NotNull
    private Button controlButton;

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
