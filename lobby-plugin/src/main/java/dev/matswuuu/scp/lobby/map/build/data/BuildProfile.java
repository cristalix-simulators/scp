package dev.matswuuu.scp.lobby.map.build.data;

import dev.matswuuu.scp.plugin.map.structure.GameMap;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class BuildProfile {

    Map<UUID, BuildMapData> maps = new HashMap<>();

}
