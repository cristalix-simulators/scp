package dev.matswuuu.scp.plugin.map.scheme.door;

import dev.matswuuu.scp.plugin.map.scheme.MapScheme;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.util.Vector;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AbstractDoorScheme extends MapScheme {

    @NotNull
    Vector doorPos1;
    @NotNull
    Vector doorPos2;

}