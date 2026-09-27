package dev.matswuuu.scp;

import dev.matswuuu.scp.map.SCPMapService;
import dev.matswuuu.scp.map.Schematic;
import dev.matswuuu.scp.map.packet.LoadGameMapPackage;
import dev.matswuuu.scp.map.packet.RequestLoadGameMapPackage;
import dev.matswuuu.scp.map.scheme.GameScheme;
import dev.matswuuu.scp.map.structure.GameMap;
import dev.matswuuu.scp.mapgen.MapGeneratorConfig;
import dev.matswuuu.scp.mapgen.PregenPaths;
import dev.matswuuu.scp.mapgen.PregenTemplates;
import dev.matswuuu.scp.util.WorldFolder;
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
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class RootSCPMapService extends SCPMapService {

    private static final List<Integer> ROTATIONS = List.of(0, 90, 180, 270);
    private static final String NAMESPACE = System.getenv("SCP_NAMESPACE");
    private static final String CACHE_PATH = "/server/scheme-cache";
    private static final Vector PREGEN_OFFSET = new Vector(0, 100, 0);
    /**
     * Single-threaded on purpose: world copies are large and serialising them keeps concurrent
     * arena requests from thrashing the same disk, and keeps copy order deterministic.
     */
    private static final ExecutorService PREGEN_COPY_EXECUTOR =
            Executors.newSingleThreadExecutor(runnable -> {
                var thread = new Thread(runnable, "pregen-world-copy");
                thread.setDaemon(true);
                return thread;
            });

    private final ISocketClient socketClient;
    private final Map<Long, CompletableFuture<?>> schemeLoads = new ConcurrentHashMap<>();
    private final PregenTemplates pregenTemplates = new PregenTemplates();
    private final Set<UUID> servingArenas = ConcurrentHashMap.newKeySet();
    private volatile boolean pregenFailed;

    public RootSCPMapService(ObjectMapper objectMapper, IMapService mapService, Plugin plugin,
                              MapGeneratorConfig generatorConfig) {
        super(objectMapper, mapService);
        this.socketClient = ISocketClient.get();

        socketClient.registerCapabilities(
                Capability.builder()
                        .className(RequestLoadGameMapPackage.class.getName())
                        .namespace(NAMESPACE)
                        .notification(true)
                        .build()
        );
        if (SCPPlugin.PROFILE.equalsIgnoreCase("dev")) {
            socketClient.addListener(RequestLoadGameMapPackage.class, (_, packet) ->
                    handleOnDemandRequest(plugin, packet));
        } else {
            socketClient.addListener(RequestLoadGameMapPackage.class, (_, packet) ->
                    handlePregenRequest(packet));
            startPregeneration(plugin, generatorConfig);
        }

        init();
    }

    private void handleOnDemandRequest(Plugin plugin, RequestLoadGameMapPackage packet) {
        var jsonMap = packet.getGameMap();
        var gameMap = fromJson(jsonMap);
        log.info("Creating world for map {}", jsonMap);

        Bukkit.getScheduler().runTask(plugin, () -> {
            var offset = packet.getOffset();
            var worldName = "arena-" + jsonMap.hashCode();
            UUID arenaId = packet.getArenaId();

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
    }

    private void handlePregenRequest(RequestLoadGameMapPackage packet) {
        var mapKey = packet.getMapName();
        var template = pregenTemplates.find(mapKey);
        if (template == null) {
            log.error("No pregenerated map for '{}' (arena {}), ignoring request", mapKey, packet.getArenaId());
            return;
        }
        var arenaId = packet.getArenaId();
        if (arenaId == null) {
            log.error("Load request for map '{}' has no arena id, ignoring request", mapKey);
            return;
        }
        // Suppresses a duplicate LoadGameMapPackage reply to an arena that is already being served;
        // concurrent copies of *different* arenas are serialised by the single-threaded executor.
        if (!servingArenas.add(arenaId)) {
            log.warn("Already serving a pregenerated map to arena {}, ignoring duplicate request", arenaId);
            return;
        }
        // Copying a pregenerated world is large, blocking filesystem I/O, so it runs on its own
        // thread: on the tick loop it would stall every other server task (and trip Paper's
        // watchdog when several arenas start at once), and on the P13N netty listener it would
        // block all inter-server traffic for the duration. socketClient.write is safe here too:
        // it was issued from the netty thread before, so it has no main-thread requirement.
        try {
            PREGEN_COPY_EXECUTOR.execute(() -> {
                try {
                    // Anchor both the template and the copy on the same resolved container: the
                    // pregenerated world is written by UtilWorld.createWorld into the container
                    // and the arena copy must be judged against that very directory.
                    var container = Bukkit.getWorldContainer().toPath().toAbsolutePath().normalize();
                    var arenaWorld = PregenTemplates.arenaWorld(
                            container, packet.getWorldPath(), arenaId);
                    var sourceDir = container.resolve(template.worldName()).toFile();
                    copyWorldDir(sourceDir, arenaWorld.dir().toFile());
                    // The copy is judged here too, on the same directory the game server will judge,
                    // so both ends of the handoff log a broken copy and the operator can tell which
                    // side is holding it. This check only describes the folder as it is RIGHT NOW: it
                    // cannot see anything that happens to the copy afterwards (the game server clears
                    // its arena folder on enable, from another process and without a lock).
                    // It deliberately does not gate the reply: the game server runs the identical
                    // predicate on the identical directory and refuses the load itself, with a better
                    // message because it knows the arena id. Refusing here instead would turn a
                    // per-request problem into a per-map permanent outage, and the protocol has no
                    // failure packet, so a refusal here could only be a log line while every request
                    // for that map left an arena waiting forever (as the catch below shows).
                    var destination = arenaWorld.dir().toAbsolutePath().normalize();
                    var problems = WorldFolder.validate(destination);
                    if (!problems.isEmpty()) {
                        log.warn("Pregenerated map '{}' ({}) copied for arena {} is not a usable Minecraft"
                                        + " world ('{}': {}). The game server will refuse to load it.",
                                mapKey, template.worldName(), arenaId, destination, String.join("; ", problems));
                    }
                    log.info("Serving pregenerated map '{}' ({}) to arena {}", mapKey, template.worldName(), arenaId);
                    socketClient.write(NAMESPACE, new LoadGameMapPackage(
                            arenaId,
                            arenaWorld.name(),
                            PREGEN_OFFSET.clone()));
                } catch (Exception e) {
                    // There is no failure packet in the protocol, so the arena can only be left waiting.
                    log.error("Failed to serve pregenerated map '{}' to arena {}, arena is left waiting for a map",
                            mapKey, arenaId, e);
                } finally {
                    servingArenas.remove(arenaId);
                }
            });
        } catch (Exception e) {
            servingArenas.remove(arenaId);
            log.error("Failed to schedule the pregenerated world copy for arena {}, arena is left waiting for a map",
                    arenaId, e);
        }
    }

    private void startPregeneration(Plugin plugin, MapGeneratorConfig config) {
        var jobs = new ArrayDeque<PregenJob>();
        var taken = new HashSet<String>();
        var queuedPaths = new HashSet<String>();
        for (var e : config.getMaps().entrySet()) {
            var mapName = e.getKey();
            for (var mapPath : e.getValue()) {
                // A duplicated path would be pregenerated under a fresh unique world name and then
                // be unreachable, because registering it cannot displace the first one.
                if (!queuedPaths.add(mapPath)) {
                    log.warn("Map '{}' lists '{}' more than once, skipping the duplicate", mapName, mapPath);
                    continue;
                }
                var worldName = PregenPaths.uniqueName(PregenPaths.relativeWorldName(mapName, mapPath), taken);
                jobs.add(new PregenJob(mapName, mapPath, worldName));
            }
        }
        if (jobs.isEmpty()) {
            log.warn("No maps configured for pregeneration ({}), nothing to generate",
                    MapGeneratorConfig.CONFIG_KEY);
            log.info("KUBE_DATA_READY");
            return;
        }
        this.pregenFailed = false;
        if (!cleanPregenDirs(jobs)) {
            pregenFailed = true;
            log.error("Pregeneration aborted, KUBE_DATA_READY will not be printed");
            return;
        }
        generateNext(plugin, jobs);
    }

    private boolean cleanPregenDirs(Deque<PregenJob> jobs) {
        var ok = true;
        for (var job : jobs) {
            var dir = Bukkit.getWorldContainer().toPath().resolve(job.worldName());
            if (Files.exists(dir)) {
                try {
                    FileUtils.deleteDirectory(dir.toFile());
                    log.info("Deleted stale pregenerated world '{}'", job.worldName());
                } catch (IOException e) {
                    log.error("Failed to delete stale pregenerated world '{}'", job.worldName(), e);
                    ok = false;
                }
            }
        }
        return ok;
    }

    private void generateNext(Plugin plugin, Deque<PregenJob> jobs) {
        var job = jobs.poll();
        if (job == null) {
            log.info("Pregeneration finished, {} pregenerated templates available", pregenTemplates.size());
            if (pregenFailed) {
                log.error("Pregeneration finished with failures, KUBE_DATA_READY will not be printed");
            } else {
                log.info("KUBE_DATA_READY");
            }
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                var gameMap = getGameMap(job.mapPath());
                var world = UtilWorld.createWorld(null, job.worldName(), false, false);
                var targetLocation = WorldUtil.getLocation(world, PREGEN_OFFSET);
                loadMap(gameMap, targetLocation).whenComplete((_, error) -> {
                    if (error != null) {
                        pregenFailed = true;
                        log.error("Failed to pregenerate map '{}' ({})", job.mapName(), job.mapPath(), error);
                        Bukkit.getScheduler().runTask(plugin, () -> generateNext(plugin, jobs));
                        return;
                    }
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        try {
                            world.save();
                            Bukkit.unloadWorld(world, true);
                            pregenTemplates.register(job.mapName(), job.mapPath(), job.worldName());
                            log.info("Pregenerated map '{}' as '{}'", job.mapName(), job.worldName());
                        } catch (Exception e) {
                            pregenFailed = true;
                            log.error("Failed to save pregenerated map '{}' ({})", job.mapName(), job.mapPath(), e);
                        }
                        generateNext(plugin, jobs);
                    });
                });
            } catch (Exception e) {
                pregenFailed = true;
                log.error("Failed to pregenerate map '{}' ({})", job.mapName(), job.mapPath(), e);
                generateNext(plugin, jobs);
            }
        });
    }

    private record PregenJob(String mapName, String mapPath, String worldName) {
    }

    @SneakyThrows
    private void copyWorld(UUID arenaId, String worldPath,
                           String sourceWorld, Vector offset) {
        String targetWorldName = arenaId.toString();
        File sourceDir = new File("/server/" + sourceWorld);
        File targetDir = new File(worldPath, targetWorldName);

        copyWorldDir(sourceDir, targetDir);
        socketClient.write(NAMESPACE, new LoadGameMapPackage(arenaId, "arena/" + targetWorldName, offset));
    }

    /**
     * Copies a world folder into a per-arena folder, replacing whatever was there before. Both the
     * on-demand and the pregenerated path go through here so they cannot drift apart.
     * <p>
     * The copy is staged next to the target and published with a single rename, so the destination
     * is never observed half-populated. Copying straight into the live folder could otherwise leave
     * a {@code level.dat} plus one surviving chunk behind after an interrupted copy (or after the
     * game server deleted the folder from another process), and such a folder passes validation and
     * loads as a mostly-void world: the same symptom class as a copy that never arrived.
     */
    private void copyWorldDir(File sourceDir, File targetDir) throws IOException {
        // A SIBLING of the target, so the publishing move stays within one filesystem and is a rename.
        var staging = new File(targetDir.getParentFile(), targetDir.getName() + ".staging");
        FileUtils.deleteDirectory(staging);
        Files.createDirectories(targetDir.getParentFile().toPath());
        FileUtils.deleteDirectory(targetDir);
        FileUtils.copyDirectory(sourceDir, staging);
        Files.deleteIfExists(staging.toPath().resolve("session.lock"));
        Files.deleteIfExists(staging.toPath().resolve("uid.dat"));
        publishStaging(staging, targetDir);

        log.info("Copied world from '{}' to '{}'", sourceDir.getAbsolutePath(), targetDir.getAbsolutePath());
    }

    private static void publishStaging(File staging, File targetDir) throws IOException {
        try {
            Files.move(staging.toPath(), targetDir.toPath(), StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            // Some mounts (and some container overlay/network filesystems) cannot rename; the plain
            // move is the best that can be done there.
            Files.move(staging.toPath(), targetDir.toPath());
        }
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
                var rotation = structure.getRotation();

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
