package dev.matswuuu.scp.plugin.map.packet;

import dev.matswuuu.scp.plugin.map.structure.GameMap;
import dev.matswuuu.scp.plugin.match.MatchData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.util.Vector;
import ru.cristalix.core.network.CorePackage;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class LoadGameMapPackage extends CorePackage {

    String mapPath;
    String worldPath;
    Vector pos;

    @Setter
    @NonFinal
    String worldName;

}
