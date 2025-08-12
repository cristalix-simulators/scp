package dev.matswuuu.scp.game.map.configuration.scheme.door;

import dev.matswuuu.scp.game.map.WorldObject;
import dev.matswuuu.scp.game.map.annotation.StructureType;
import dev.matswuuu.scp.game.map.configuration.scheme.MapScheme;
import dev.matswuuu.scp.game.map.configuration.structure.door.DoorStructure;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

import java.util.Set;

@StructureType(DoorStructure.class)
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DoorScheme extends AbstractDoorScheme {

    @NotNull
    Set<Banner> banners;
    @NotEmpty
    @NotNull
    Set<Button> buttons;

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
