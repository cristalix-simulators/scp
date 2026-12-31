package dev.matswuuu.scp.map.scheme;

import lombok.EqualsAndHashCode;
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

    @EqualsAndHashCode.Exclude
    @Setter
    @NonFinal
    World world;

}
