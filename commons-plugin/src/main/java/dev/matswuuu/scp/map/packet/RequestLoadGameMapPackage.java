package dev.matswuuu.scp.map.packet;

import com.google.gson.JsonObject;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.util.Vector;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class RequestLoadGameMapPackage extends CorePackage {

    UUID arenaId;
    String mapName;
    String gameMap;
    String worldPath;
    Vector offset;

}
