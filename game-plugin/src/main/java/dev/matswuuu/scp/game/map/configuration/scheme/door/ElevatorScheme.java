package dev.matswuuu.scp.game.map.configuration.scheme.door;

import dev.matswuuu.scp.game.map.WorldObject;
import dev.matswuuu.scp.game.map.annotation.StructureType;
import dev.matswuuu.scp.game.map.configuration.structure.door.ElevatorStructure;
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

    @NotNull
    Vector platformPos1;
    @NotNull
    Vector platformPos2;
    @NotNull
    Button callButton;
    @NotNull
    Button controlButton;

    public static class Button extends WorldObject {

        public Button(Vector pos, BlockFace face) {
            super(pos, face);
        }

    }

}
