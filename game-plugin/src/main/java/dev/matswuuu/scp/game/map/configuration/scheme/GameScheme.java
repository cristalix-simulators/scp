package dev.matswuuu.scp.game.map.configuration.scheme;

import lombok.Value;

import java.util.Map;

@Value
public class GameScheme {

    String mapGroup;
    String mapName;
    Map<String, MapScheme> schemes;

}
