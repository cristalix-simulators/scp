package dev.matswuuu.scp;

import dev.matswuuu.scp.map.SCPMapService;
import dev.matswuuu.scp.map.Schematic;
import dev.matswuuu.scp.map.packet.LoadGameMapPackage;
import dev.matswuuu.scp.map.packet.RequestLoadGameMapPackage;
import dev.matswuuu.scp.map.scheme.GameScheme;
import dev.matswuuu.scp.map.structure.GameMap;
import dev.matswuuu.scp.util.WorldUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.util.UtilWorld;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
public class RootSCPMapService extends SCPMapService {

    private static final List<Integer> ROTATIONS = List.of(0, 90, 180, 270);
    private static final String NAMESPACE = System.getenv("SCP_NAMESPACE");
    private static final String CACHE_PATH = "/server/scheme-cache";

    private final ISocketClient socketClient;

    public RootSCPMapService(ObjectMapper objectMapper, IMapService mapService, Plugin plugin) {
        super(objectMapper, mapService);
        this.socketClient = ISocketClient.get();

        socketClient.registerCapabilities(
                Capability.builder()
                        .className(RequestLoadGameMapPackage.class.getName())
                        .namespace(NAMESPACE)
                        .notification(true)
                        .build()
        );
        socketClient.addListener(RequestLoadGameMapPackage.class, (_, packet) -> {
            var jsonMap = packet.getGameMap();
            var gameMap = fromJson(jsonMap);
            log.info("Creating world for map {}", jsonMap);

            Bukkit.getScheduler().runTask(plugin, () -> {
                var offset = packet.getOffset();
                var worldName = String.valueOf(jsonMap.hashCode());
                UUID arenaId = packet.getArenaId();
                String worldPath = packet.getWorldPath();

                if (Files.exists(Bukkit.getWorldContainer().toPath().resolve(worldName))) {
                    copyWorld(arenaId, worldPath, worldName, offset);
                } else {
                    var world = UtilWorld.createWorld(null, worldName, false, false);
                    var targetLocation = WorldUtil.getLocation(world, offset);
                    loadMap(gameMap, targetLocation)
                            .exceptionally(e -> {
                                log.error("Failed to load map {}", jsonMap, e);
                                return null;
                            })
                            .join();
                    world.save();
                    Bukkit.unloadWorld(world, true);
                }
            });
        });

        init();
    }

    @SneakyThrows
    private void copyWorld(UUID arenaId, String worldPath,
                           String sourceWorld, Vector offset) {
        String targetWorldName = arenaId.toString();
        File sourceDir = new File(Bukkit.getWorldContainer(), sourceWorld);
        File targetDir = new File(worldPath, targetWorldName);

        Files.createDirectories(Paths.get(worldPath));
        FileUtils.deleteDirectory(targetDir);
        FileUtils.copyDirectory(sourceDir, targetDir);
        Files.deleteIfExists(targetDir.toPath().resolve("session.lock"));

        log.info("Copied world from '{}' to '{}'", sourceDir.getAbsolutePath(), targetDir.getAbsolutePath());
        socketClient.write(NAMESPACE, new LoadGameMapPackage(arenaId, targetWorldName, offset));
    }

    public void init() {
        try {
            var directory = Paths.get(CACHE_PATH).toFile();
            if (directory.exists() && directory.isDirectory()) {
                FileUtils.cleanDirectory(directory);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        var worldDirs = Bukkit.getWorldContainer().listFiles(File::isDirectory);
        if (worldDirs != null) {
            for (var worldDir : worldDirs) {
                try {
                    WorldUtil.disableWorld(worldDir.getName());
                    FileUtils.deleteDirectory(worldDir);
                    log.info("Deleted world '{}'", worldDir.getName());
                } catch (IOException e) {
                    log.error("Failed to delete world '{}'", worldDir.getName(), e);
                }
            }
        }
    }

    private Path getSchemesDir(String schemePath) {
        var hash = schemePath.hashCode();
        return Paths.get(CACHE_PATH, String.valueOf(hash));
    }

    @SneakyThrows
    private File getSchemeDir(String schemePath, String schemeId, int rotation) {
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

            for (var structure : gameMap.getSourceStructures()) {
                structure.getPos().add(offset.toBlockVector());

                var schemeId = structure.getSchemeId();
                var rotation = structure.getRotation();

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
