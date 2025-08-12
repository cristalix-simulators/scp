package dev.matswuuu.scp.game.map.configuration.scheme;

import dev.matswuuu.scp.game.map.annotation.StructureType;
import dev.matswuuu.scp.game.map.configuration.structure.ContainerStructure;
import dev.matswuuu.scp.game.map.configuration.structure.ItemHolderStructure;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.util.Vector;
import org.springframework.validation.annotation.Validated;

import java.util.Arrays;

@StructureType(ItemHolderStructure.class)
@Validated
@Jacksonized
@SuperBuilder
public class ItemHolderScheme extends MapScheme {

}
