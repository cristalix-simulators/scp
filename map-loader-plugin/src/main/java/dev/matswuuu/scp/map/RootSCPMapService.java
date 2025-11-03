package dev.matswuuu.scp.map;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.scp.plugin.arena.SCPArena;
import dev.matswuuu.scp.plugin.map.SCPMapService;
import dev.matswuuu.scp.plugin.map.structure.GameMap;
import dev.matswuuu.sprukkit.game.world.data.GameWorld;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.spigotmc.AsyncCatcher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import ru.cristalix.core.map.IMapService;

import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class RootSCPMapService extends SCPMapService {

    public RootSCPMapService(ObjectMapper objectMapper, IMapService mapService) {
        super(objectMapper, mapService);
    }

    @Async
    public CompletableFuture<GameMap> loadMap(GameMap gameMap, Location targetLocation) {
        AsyncCatcher.enabled = false;

        var gameScheme = getGameScheme(gameMap.getData().getSchemeData().getPath());
        gameMap.setScheme(gameScheme);
        var start = System.currentTimeMillis();

        var offset = targetLocation.toVector();

        var mapGroup = gameScheme.getMapGroup();
        var mapName = gameScheme.getMapName();
        return loadTmpMap(mapGroup, mapName, loadedMap -> {
            var sourceWorld = loadedMap.getWorld();
            var schemeMap = gameScheme.getSchemes();

            for (var structure : gameMap.getStructures()) {
                structure.getPos().add(offset.toBlockVector());

                var schemeId = structure.getSchemeId();
                var scheme = schemeMap.get(schemeId);
                Assert.notNull(scheme, "Scheme with id '%s' not found".formatted(schemeId));

                var sourcePivot = WorldUtil.getLocation(sourceWorld, scheme.getPivot());
                var sourceLoc1 = WorldUtil.getLocation(sourceWorld, scheme.getPos1());
                var sourceLoc2 = WorldUtil.getLocation(sourceWorld, scheme.getPos2());

                var targetLoc = WorldUtil.getLocation(sourceWorld, structure.getPos(), structure.getFace());
                WorldUtil.copyBlocks(sourceLoc1, sourceLoc2, sourcePivot, targetLoc);
            }

            var end = System.currentTimeMillis();
            log.info("Loaded map in {} ms", end - start);
            AsyncCatcher.enabled = true;

            return gameMap;
        });
    }

}
