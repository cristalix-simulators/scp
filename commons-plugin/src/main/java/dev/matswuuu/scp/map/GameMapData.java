package dev.matswuuu.scp.map;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GameMapData {

    String path;
    MapSchemeData schemeData;

}
