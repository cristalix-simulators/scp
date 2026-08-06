package dev.matswuuu.scp.arena;

import com.google.common.reflect.TypeToken;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.map.GameSCPMapService;
import dev.matswuuu.scp.map.SCPMapService;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.util.MetadataKey;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.multiarena.ArenaCreator;
import ru.cristalix.core.multiarena.ArenaData;
import ru.cristalix.core.multiarena.IArena;

import java.util.Map;
import java.util.UUID;

@Slf4j
public class SCPArenaCreator implements ArenaCreator<IArena> {

    private final Plugin plugin;
    private final GameSCPMapService mapService;
    private final ConfigSupplier<MapConfig> mapConfig;

    public SCPArenaCreator(Plugin plugin,
                           GameSCPMapService mapService,
                           ConfigSupplier<MapConfig> mapConfig) {
        this.plugin = plugin;
        this.mapService = mapService;
        this.mapConfig = mapConfig;
    }

    private Map<UUID, Map<String, String>> getPlayerMetadata(ArenaData arenaData) {
        var settings = arenaData.getInfo().getSettings();
        return GlobalSerializers.fromJson(settings.get("playerMetadata"),
                new TypeToken<Map<UUID, Map<String, String>>>(){}.getType());
    }

    @Override
    public GameSCPArena createArena(ArenaData arenaData) {
        var metadata = arenaData.getMetadata();

        String mapPath;
        if (metadata.has("mapPath")) {
            mapPath = metadata.get("mapPath").getAsString();
        } else {
            var playerMetadata = getPlayerMetadata(arenaData);
            var playerMap = playerMetadata.entrySet().stream()
                    .filter(e -> e.getValue().containsKey(MetadataKey.CHOSEN_MAP))
                    .findFirst()
                    .orElse(null);
            if (playerMap != null) {
                var playerId = playerMap.getKey();
                mapPath = playerMap.getValue().get(MetadataKey.CHOSEN_MAP);
                log.info("Using chosen map {} from {}", mapPath, playerId);
            } else {
                mapPath = mapConfig.get().getDefaultMap();
                log.warn("Map path is not set, using default: {}", mapPath);
            }
        }

        var gameMap = mapService.getGameMap(mapPath);
        GameSCPArena arena = new GameSCPArena(plugin, arenaData, gameMap);
        mapService.requestLoadMap(arena, gameMap);
        return arena;
    }

}
