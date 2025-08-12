package dev.matswuuu.scp.game.map.configuration.structure;

import lombok.Value;

import java.util.List;

@Value
public class MapLayer {

    String value;
    List<MapStructure<?>> structures;

}
