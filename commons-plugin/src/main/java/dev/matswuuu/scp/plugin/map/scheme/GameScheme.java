package dev.matswuuu.scp.plugin.map.scheme;

import dev.matswuuu.scp.plugin.map.Schematic;
import lombok.EqualsAndHashCode;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;
import org.bukkit.World;

import java.io.File;
import java.util.Map;

@Value
public class GameScheme {

    String mapGroup;
    String mapName;
    Map<String, MapScheme> schemes;

    @EqualsAndHashCode.Exclude
    @Setter
    @NonFinal
    World world;

}
