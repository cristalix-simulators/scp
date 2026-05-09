package dev.matswuuu.scp.lobby.map.build;

import dev.matswuuu.scp.plugin.map.scheme.GameScheme;
import dev.matswuuu.scp.util.Pos;
import dev.matswuuu.scp.plugin.map.scheme.MapScheme;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.World;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class PlayerBuildData {

    final UUID mapId;

    Set<BuildStructure> structures = new HashSet<>();
    String schemeUrl;
    GameScheme scheme;
    World world;

    MapScheme currentScheme;

    public Set<Pos> getPlacedBlocks() {
        return structures.stream()
                .flatMap(structure -> structure.getBlocks().stream())
                .collect(Collectors.toSet());
    }

}
