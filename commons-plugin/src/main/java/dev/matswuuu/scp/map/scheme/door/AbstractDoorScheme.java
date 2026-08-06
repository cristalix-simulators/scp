package dev.matswuuu.scp.map.scheme.door;

import dev.matswuuu.scp.map.scheme.MapScheme;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.util.Vector;

@Getter
@Setter
public class AbstractDoorScheme extends MapScheme {

    @NotNull
    private Vector doorPos1;
    @NotNull
    private Vector doorPos2;

}