package dev.matswuuu.scp.map.scheme.door;

import dev.matswuuu.scp.map.WorldObject;
import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.door.DoorStructure;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

import java.util.Set;

@StructureType(DoorStructure.class)
@Getter
@Setter
public class DoorScheme extends AbstractDoorScheme {

    public static final String TYPE = "door";

    @NotNull
    private Set<Banner> banners;
    @NotEmpty
    @NotNull
    private Set<Button> buttons;

    @Override
    public String getObjectType() {
        return TYPE;
    }

    public static class Banner extends WorldObject {

        public Banner(Vector pos, BlockFace face) {
            super(pos, face);
        }

    }

    public static class Button extends WorldObject {

        public Button(Vector pos, BlockFace face) {
            super(pos, face);
        }

    }

}
