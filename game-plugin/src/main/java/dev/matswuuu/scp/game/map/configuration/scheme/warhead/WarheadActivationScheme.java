package dev.matswuuu.scp.game.map.configuration.scheme.warhead;

import dev.matswuuu.scp.game.map.WorldObject;
import dev.matswuuu.scp.game.map.annotation.StructureType;
import dev.matswuuu.scp.game.map.configuration.Area;
import dev.matswuuu.scp.game.map.configuration.scheme.MapScheme;
import dev.matswuuu.scp.game.map.configuration.structure.ContainerStructure;
import dev.matswuuu.scp.game.map.configuration.structure.warhead.WarheadActivationStructure;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;
import org.springframework.validation.annotation.Validated;

@StructureType(WarheadActivationStructure.class)
@Validated
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WarheadActivationScheme extends MapScheme {

    @NotNull
    WarheadScreen screen;

}

