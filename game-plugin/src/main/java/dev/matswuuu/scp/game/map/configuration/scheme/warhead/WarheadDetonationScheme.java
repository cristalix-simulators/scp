package dev.matswuuu.scp.game.map.configuration.scheme.warhead;

import dev.matswuuu.scp.game.map.WorldObject;
import dev.matswuuu.scp.game.map.annotation.StructureType;
import dev.matswuuu.scp.game.map.configuration.scheme.MapScheme;
import dev.matswuuu.scp.game.map.configuration.structure.ContainerStructure;
import dev.matswuuu.scp.game.map.configuration.structure.warhead.WarheadDetonationStructure;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.springframework.validation.annotation.Validated;

@StructureType(WarheadDetonationStructure.class)
@Validated
@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WarheadDetonationScheme extends MapScheme {

    @NotNull
    WarheadScreen screen;

}
