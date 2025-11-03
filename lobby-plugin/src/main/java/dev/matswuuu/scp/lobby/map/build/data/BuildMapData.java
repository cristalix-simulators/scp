package dev.matswuuu.scp.lobby.map.build.data;

import dev.matswuuu.scp.lobby.map.build.BuildStructure;
import dev.matswuuu.scp.plugin.map.structure.GameMap;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class BuildMapData {

    UUID id = UUID.randomUUID();
    String schemeUrl;
    Set<BuildStructure> structures;
    long lastEditTime;

}
