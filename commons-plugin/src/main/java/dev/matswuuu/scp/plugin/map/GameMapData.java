package dev.matswuuu.scp.plugin.map;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GameMapData {

    String path;
    MapSchemeData schemeData;

}
