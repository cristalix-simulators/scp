package dev.matswuuu.scp.map.scheme;

import dev.matswuuu.scp.map.WorldObject;
import dev.matswuuu.scp.map.Area;
import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.structure.SCP914Structure;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

import java.time.Duration;

@StructureType(SCP914Structure.class)
@Getter
@Setter
public class SCP914Scheme extends MapScheme {

    public static final String TYPE = "scp-914";

    // todo: move to config somehow
    @NotNull
    private Duration preparingDuration = Duration.ofSeconds(5);
    @NotNull
    private Duration workingDuration = Duration.ofSeconds(10);

    @NotNull
    private Area inputDoor;
    @NotNull
    private Area inputArea;
    @NotNull
    private Label inputLabel;

    @NotNull
    private Area outputDoor;
    @NotNull
    private Area outputArea;
    @NotNull
    private Label outputLabel;

    @NotNull
    private Control control;

    @Override
    public String getObjectType() {
        return TYPE;
    }

    public static class Label extends WorldObject {

        public Label(Vector pos, BlockFace face) {
            super(pos, face);
        }

    }

    public static class Control extends WorldObject {

        public Control(Vector pos, BlockFace face) {
            super(pos, face);
        }

    }

}
