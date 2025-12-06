package dev.matswuuu.scp.map;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.scp.plugin.map.SCPMapService;
import dev.matswuuu.scp.plugin.map.Schematic;
import dev.matswuuu.scp.plugin.map.scheme.GameScheme;
import dev.matswuuu.scp.plugin.map.structure.GameMap;
import dev.matswuuu.sprukkit.util.WorldUtil;
import jakarta.annotation.PostConstruct;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.bukkit.Location;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import ru.cristalix.core.map.IMapService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class RootSCPMapService extends SCPMapService {

    private static final List<Integer> ROTATIONS = List.of(0, 90, 180, 270);
    private static final String CACHE_PATH = "map-cache";

    public RootSCPMapService(ObjectMapper objectMapper, IMapService mapService) {
        super(objectMapper, mapService);
    }

    @PostConstruct
    public void init() {
        try {
            var directory = Paths.get(CACHE_PATH).toFile();
            FileUtils.cleanDirectory(directory);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        WorldUtil.disableWorld("world_nether");
        WorldUtil.disableWorld("world_the_end");
    }

    private Path getSchemesDir(String schemePath) {
        var hash = schemePath.hashCode();
        return Paths.get(CACHE_PATH, String.valueOf(hash));
    }

    private File getSchemeDir(String schemePath, String schemeId, int rotation) throws IOException {
        var directory = getSchemesDir(schemePath);
        var schemeDir = directory.resolve("%s-%s".formatted(schemeId, rotation));
        if (!Files.exists(schemeDir)) {
            Files.createDirectories(schemeDir);
        }

        return schemeDir.toFile();
    }

    private CompletableFuture<?> loadScheme(String schemePath, GameScheme gameScheme) {
        var schemesDir = getSchemesDir(schemePath);
        if (Files.exists(schemesDir)) return CompletableFuture.completedFuture(null);

        var mapGroup = gameScheme.getMapGroup();
        var mapName = gameScheme.getMapName();
        return loadTmpMap(mapGroup, mapName, loadedMap -> {
            var sourceWorld = loadedMap.getWorld();
            var schemeMap = gameScheme.getSchemes();

            for (var e : schemeMap.entrySet()) {
                var schemeId = e.getKey();
                var scheme = e.getValue();

                for (var rotation : ROTATIONS) {
                    var start = System.currentTimeMillis();
                    log.info("Loading schematic for scheme {} (rotation {})", schemeId, rotation);

                    var schemeDir = getSchemeDir(schemePath, schemeId, rotation);
                    var schematic = new Schematic();

                    var pivot = WorldUtil.getLocation(sourceWorld, scheme.getPivot());
                    var loc1 = WorldUtil.getLocation(sourceWorld, scheme.getPos1());
                    var loc2 = WorldUtil.getLocation(sourceWorld, scheme.getPos2());

                    schematic.saveLargeSchematic(
                            sourceWorld,
                            pivot,
                            loc1,
                            loc2,
                            rotation,
                            schemeDir
                    );

                    var end = System.currentTimeMillis();
                    log.info("Loaded schematic for scheme {} (rotation {}) in {}ms", schemeId, rotation, end - start);
                }
            }

            return loadedMap;
        });
    }

    @SneakyThrows
    public CompletableFuture<GameMap> loadMap(GameMap gameMap, Location targetLocation) {
        var start = System.currentTimeMillis();

        var schemePath = gameMap.getSchemePath();
        var gameScheme = getGameScheme(schemePath);
        gameMap.setScheme(gameScheme);
        return loadScheme(schemePath, gameScheme).thenApply(_ -> {
            var schematic = new Schematic();
            var world = targetLocation.getWorld();
            var offset = targetLocation.toVector();
            var schemeMap = gameScheme.getSchemes();

            for (var structure : gameMap.getSourceStructures()) {
                structure.getPos().add(offset.toBlockVector());

                var schemeId = structure.getSchemeId();
                var scheme = schemeMap.get(schemeId);
                var rotation = structure.getRotation();
                Assert.notNull(scheme, "Scheme with id '%s' not found".formatted(schemeId));

                try {
                    var schemeDir = getSchemeDir(schemePath, schemeId, rotation);
                    var location = WorldUtil.getLocation(world, structure.getPos(), structure.getFace());
                    schematic.loadLargeSchematic(world, location, schemeDir);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            var end = System.currentTimeMillis();
            log.info("Loaded map in {} ms", end - start);

            return gameMap;
        });
    }

}
