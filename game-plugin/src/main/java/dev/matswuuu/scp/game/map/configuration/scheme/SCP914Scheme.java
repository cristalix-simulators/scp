package dev.matswuuu.scp.game.map.configuration.scheme;

import dev.matswuuu.scp.game.map.WorldObject;
import dev.matswuuu.scp.game.map.annotation.StructureType;
import dev.matswuuu.scp.game.map.configuration.Area;
import dev.matswuuu.scp.game.map.configuration.structure.SCP914Structure;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@StructureType(SCP914Structure.class)
@Validated
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SCP914Scheme extends MapScheme {

    // todo: move to config somehow
    @NotNull
    @Builder.Default
    Duration preparingDuration = Duration.ofSeconds(5);
    @NotNull
    @Builder.Default
    Duration workingDuration = Duration.ofSeconds(10);

    @NotNull
    Area inputDoor;
    @NotNull
    Area inputArea;
    @NotNull
    Label inputLabel;

    @NotNull
    Area outputDoor;
    @NotNull
    Area outputArea;
    @NotNull
    Label outputLabel;

    @NotNull
    Control control;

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
