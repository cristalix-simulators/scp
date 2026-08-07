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
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.Main;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.p13n.request.P13nGiveRequest;
import ru.cristalix.core.util.UtilWorld;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class RootSCPMapService extends SCPMapService {

    private static final List<Integer> ROTATIONS = List.of(0, 90, 180, 270);
    private static final String NAMESPACE = System.getenv("SCP_NAMESPACE");
    private static final String CACHE_PATH = "/server/scheme-cache";

    private final ISocketClient socketClient;
    private final Map<Long, CompletableFuture<?>> schemeLoads = new ConcurrentHashMap<>();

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
                var worldName = "arena-" + jsonMap.hashCode();
                UUID arenaId = packet.getArenaId();
                String worldPath = packet.getWorldPath();

                boolean exists = Files.exists(Bukkit.getWorldContainer().toPath().resolve(worldName));
                log.info("Existence state for {}: {}", worldName, exists);
                if (!exists) {
                    var world = UtilWorld.createWorld(null, worldName, false, false);
                    var targetLocation = WorldUtil.getLocation(world, offset);
                    try {
                        loadMap(gameMap, targetLocation).join();
                    } catch (Exception e) {
                        log.error("Failed to load map {}, aborting arena {}", jsonMap, arenaId, e);
                        Bukkit.unloadWorld(world, false);
                        try {
                            FileUtils.deleteDirectory(world.getWorldFolder());
                        } catch (IOException ex) {
                            log.error("Failed to delete world folder '{}'", world.getWorldFolder(), ex);
                        }
                        return;
                    }
                    world.save();
                    Bukkit.unloadWorld(world, true);
                }

                copyWorld(arenaId, "/server/arena", worldName, offset);
            });
        });

        init();
    }

    @SneakyThrows
    private void copyWorld(UUID arenaId, String worldPath,
                           String sourceWorld, Vector offset) {
        String targetWorldName = arenaId.toString();
        File sourceDir = new File("/server/" + sourceWorld);
        File targetDir = new File(worldPath, targetWorldName);

        Files.createDirectories(Paths.get(worldPath));
        FileUtils.deleteDirectory(targetDir);
        FileUtils.copyDirectory(sourceDir, targetDir);
        Files.deleteIfExists(targetDir.toPath().resolve("session.lock"));
        Files.deleteIfExists(targetDir.toPath().resolve("uid.dat"));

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

        var worldDirs = Bukkit.getWorldContainer()
                .listFiles(file -> file.isDirectory() && file.getName().startsWith("arena-"));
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

    private long getCacheKey(String schemePath) {
        return Integer.toUnsignedLong(read(schemePath).hashCode());
    }

    private Path getSchemesDir(long cacheKey) {
        return Paths.get(CACHE_PATH, String.valueOf(cacheKey));
    }

    @SneakyThrows
    private File getSchemeDir(long cacheKey, String schemeId, int rotation) {
        var directory = getSchemesDir(cacheKey);
        var schemeDir = directory.resolve("%s-%s".formatted(schemeId, rotation));
        if (!Files.exists(schemeDir)) {
            Files.createDirectories(schemeDir);
        }

        return schemeDir.toFile();
    }

    private CompletableFuture<?> loadScheme(String schemePath, GameScheme gameScheme) {
        var cacheKey = getCacheKey(schemePath);
        var schemesDir = getSchemesDir(cacheKey);
        if (Files.exists(schemesDir)) {
            log.info("Scheme '{}' already exists", schemePath);
            return CompletableFuture.completedFuture(null);
        }

        var future = schemeLoads.computeIfAbsent(cacheKey, _ -> {
            if (Files.exists(schemesDir)) {
                return CompletableFuture.completedFuture(null);
            }
            return loadSchemeInternal(schemePath, gameScheme);
        });
        future.whenComplete((_, error) -> {
            if (error != null) {
                schemeLoads.remove(cacheKey, future);
            }
        });
        return future;
    }

    private CompletableFuture<?> loadSchemeInternal(String schemePath, GameScheme gameScheme) {
        log.info("Loading scheme '{}'", schemePath);

        var mapGroup = gameScheme.getMapGroup();
        var mapName = gameScheme.getMapName();
        return loadTmpMap(mapGroup, mapName, loadedMap -> {
            var sourceWorld = loadedMap.getWorld();
            var schemeMap = gameScheme.getSchemes();
            log.info("Total schemes: {}", schemeMap.size());

            var schematic = new Schematic();
            var cacheKey = getCacheKey(schemePath);
            for (var e : schemeMap.entrySet()) {
                var schemeId = e.getKey();
                var scheme = e.getValue();

                for (var rotation : ROTATIONS) {
                    var start = System.currentTimeMillis();
                    log.info("Loading schematic for scheme {} (rotation {})", schemeId, rotation);

                    var schemeDir = getSchemeDir(cacheKey, schemeId, rotation);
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
    public CompletableFuture<Void> loadMap(GameMap gameMap, Location targetLocation) {
        var start = System.currentTimeMillis();

        var schemePath = gameMap.getSchemePath();
        var gameScheme = getGameScheme(schemePath);
        gameMap.setScheme(gameScheme);
        return loadScheme(schemePath, gameScheme).thenRun(() -> {
            var schematic = new Schematic();
            var world = targetLocation.getWorld();
            var offset = targetLocation.toVector();
            var cacheKey = getCacheKey(schemePath);

            for (var structure : gameMap.getSourceStructures()) {
                structure.getPos().add(offset.toBlockVector());

                var schemeId = structure.getSchemeId();
                var rotation = (structure.getRotation() + 180) % 360;

                log.info("Loading structure {}. pos={}, rotation={}", schemeId, structure.getPos(), rotation);

                try {
                    var schemeDir = getSchemeDir(cacheKey, schemeId, rotation);
                    var location = WorldUtil.getLocation(world, structure.getPos(), structure.getFace());
                    schematic.loadLargeSchematic(world, location, schemeDir);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            var end = System.currentTimeMillis();
            log.info("Loaded map in {} ms", end - start);
        });
    }

}
