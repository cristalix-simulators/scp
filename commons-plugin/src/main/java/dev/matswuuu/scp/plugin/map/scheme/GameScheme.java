package dev.matswuuu.scp.plugin.map.scheme;

import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;
import org.bukkit.World;

import java.util.Map;

@Value
public class GameScheme {

    String mapGroup;
    String mapName;
    Map<String, MapScheme> schemes;

    @Setter
    @NonFinal
    World world;

}
