package dev.matswuuu.scp.map;

import dev.matswuuu.scp.arena.ArenaIdlePolicy;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.game.LoadingState;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.lifecycle.LifecycleManager;
import dev.matswuuu.scp.map.structure.door.ElevatorStructure;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.role.reborn.RebornService;
import dev.matswuuu.scp.arena.SCPArena;
import dev.matswuuu.scp.map.packet.LoadGameMapPackage;
import dev.matswuuu.scp.map.packet.RequestLoadGameMapPackage;
import dev.matswuuu.scp.map.structure.GameMap;
import dev.matswuuu.scp.map.structure.MapStructure;
import dev.matswuuu.scp.util.WorldFolder;
import dev.matswuuu.scp.util.WorldUtil;
import dev.matswuuu.world.BaseWorld;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.Validate;
import org.bukkit.Bukkit;
import org.bukkit.WorldCreator;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.cristalix.core.build.BuildWorldState;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.map.MapService;
import ru.cristalix.core.multiarena.ArenaController;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.util.UtilWorld;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GameSCPMapService extends SCPMapService implements GameLifecycle {

    private static final String NAMESPACE = System.getenv("SCP_NAMESPACE");

    @Setter
    @NonFinal RebornService rebornService;
    @Setter
    @NonFinal LifecycleManager lifecycleManager;
    @Setter
    @NonFinal GameService gameService;
    Plugin plugin;
    IArenaController<IArena> arenaController;
    ISocketClient socketClient;

    public GameSCPMapService(Plugin plugin,
                             ObjectMapper objectMapper,
                             IMapService mapService,
                             IArenaController<IArena> arenaController,
                             ISocketClient socketClient) {
        super(objectMapper, mapService);
        this.plugin = plugin;
        this.arenaController = arenaController;
        this.socketClient = socketClient;

        init();
        socketClient.registerCapabilities(
                Capability.builder()
                        .className(LoadGameMapPackage.class.getName())
                        .notification(true)
                        .namespace(NAMESPACE)
                        .build()
        );
        socketClient.addListener(LoadGameMapPackage.class, (_, packet) -> {
            var worldName = packet.getWorldName();
            var offset = packet.getOffset();
            var arenaId = packet.getArenaId();
            // The reply is delivered on a network thread pool, but the arena it names is registered on
            // the main thread by the core, several statements AFTER requestLoadMap sent the request for
            // it. A pregenerated world is served in about the same millisecond the request goes out, so
            // looking the arena up here can lose that race: the map is discarded as belonging to no
            // active arena, and the arena then waits for a map that has already been sent. Hopping to
            // the main thread cannot lose it - a scheduled task cannot begin before the main thread's
            // current call stack returns, and the core registers the arena inside that same stack. The
            // delay itself is incidental and must not be optimised away. It also keeps a pool thread
            // from reading the controller's live arena list while the main thread is mutating it.
            if (!plugin.isEnabled()) {
                // runTask throws once the plugin is disabled, and there is nothing left to load a map
                // into during shutdown anyway.
                return;
            }
            Bukkit.getScheduler().runTask(plugin, () -> {
                var arena = (GameSCPArena) arenaController.getActiveArenas().stream()
                        .filter(a -> a.getData().getId().equals(arenaId))
                        .findFirst()
                        .orElse(null);
                if (arena == null) {
                    // The reply is broadcast to every game server in the realm, so a server that never
                    // asked for this map sees one for an arena that is not its own. That is expected
                    // once there is more than one game server, so this line only means a real loss on
                    // the server that did ask - cross-reference the "Requesting map" line for the id.
                    log.warn("Discarded map '{}' for arena {}: this server has no active arena with that"
                                    + " id. Expected when the map was served to another game server; on the"
                                    + " server that asked for it the arena was closed before the reply.",
                            worldName, arenaId);
                    return;
                }
                loadMap(arena, worldName, offset);
            });
        });
    }

    public void updatePlayerStructures(GameSCPArena scpArena) {
        for (var scpPlayer : scpArena.<SCPSessionPlayer>getSCPPlayers()) {
            var structure = getStructure(scpPlayer.getPlayer());
            scpPlayer.setCurrentStructure(structure);

            if (structure != null) {
                switch (structure.getScheme().getZone()) {
                    case "office" -> rebornService.increaseOfficeReachPercent(scpPlayer);
                    case "street" -> rebornService.increaseStreetReachPercent(scpPlayer);
                }
            }
        }
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        arena.getContext().every(10, _ -> updatePlayerStructures(arena));
    }

    public void init() {
        try {
            UtilWorld.createWorld(null, GameSCPArena.DEFAULT_WORLD, false, false);
            WorldUtil.disableWorld("world");
            FileUtils.deleteDirectory(new File(Bukkit.getWorldContainer(), "world"));
            var arenaDir = new File(Bukkit.getWorldContainer(), "arena");
            var arenaWorlds = arenaDir.listFiles();
            if (arenaWorlds != null) {
                for (var worldDir : arenaWorlds) {
                    FileUtils.deleteDirectory(worldDir);
                }
            }
        } catch (IOException e) {
            log.error("Failed to create empty world", e);
        }
    }

    private void initializeStructure(SCPArena arena,
                                     GameMap gameMap,
                                     MapStructure<?> structure,
                                     Vector offset) {
        var pos = structure.getPos().clone();
        structure.getPos().add(offset.toBlockVector());

        var schemeId = structure.getSchemeId();
        var gameScheme = gameMap.getScheme();
        var schemeMap = gameScheme.getSchemes();
        var scheme = schemeMap.get(schemeId);
        Validate.notNull(scheme, "Scheme with id '%s' not found".formatted(schemeId));
        try {
            structure.init(scheme, arena);
        } catch (Exception e) {
            log.error("Failed to initialize structure {}", structure.getSchemeId(), e);
        }

        var rotation = structure.getRotation();
        for (var presetStructure : scheme.getPresetStructures()) {
            presetStructure.setRotation(presetStructure.getRotation() + rotation);
            initializeStructure(arena, gameMap, presetStructure, offset.clone().add(pos));
        }

        var structureMap = gameMap.getStructureMap();
        structure.getHashes().iterator().forEachRemaining(hash -> structureMap.put(hash, structure));
    }

    public void requestLoadMap(SCPArena arena, GameMap gameMap) {
        var mapData = gameMap.getData();
        var jsonMap = read(mapData.getPath());
        var targetPos = new Vector(0, 100, 0);
        var worldPath = Bukkit.getWorldContainer().getAbsolutePath() + "/arena";
        var packet = new RequestLoadGameMapPackage(
                arena.getId(), mapData.getPath(), jsonMap, worldPath, targetPos);
        gameService.setLoadingState((GameSCPArena) arena, LoadingState.LOADING_MAP);
        socketClient.write(NAMESPACE, packet);

        log.info("Requesting map '{}' for arena {}; the arena is held out of the idle close until the"
                        + " map arrives or it is {} ms old",
                mapData.getPath(), arena.getId(), ArenaIdlePolicy.MAP_LOAD_MAX_WAIT_MILLIS);
    }

    /**
     * Ends the wait for a map that will never arrive and drops the arena. An arena waiting for its
     * map is deliberately kept out of the core's idle close (see {@code ArenaIdlePolicy}), so ending
     * the wait has to close the arena as well: the core's rule spares any arena that has a player,
     * and the queued players are exactly who is in here. Left to the core they would sit in an arena
     * with no world that can never start, and the queue service would keep feeding it because a
     * waiting arena with players in it looks like a usable game. {@code close} is the core's own
     * teardown, and it refuses a second one: it kicks the players out, unloads and deletes the world,
     * and fires the terminate event that reaps the arena from the controller.
     */
    private void giveUpWaitingForMap(GameSCPArena arena) {
        gameService.setLoadingState(arena, null);
        arena.close();
    }

    /**
     * Loads the validated world and its structures. Split out of {@link #loadMap} so each guard there
     * covers one stage and can say what actually failed. The lifecycle bring-up deliberately runs
     * outside this method: a lifecycle that throws must not be reported as a bad map world, and
     * Bukkit logs a throw out of a scheduled task and abandons it, so without a guard a failure here
     * would leave the arena waiting for a map that has already failed.
     */
    private void loadMapWorld(GameSCPArena arena,
                              String worldName,
                              Vector offset) {
        log.info("Loading world {}", worldName);
        var world = Bukkit.createWorld(new WorldCreator(worldName));
        // Paper logs and returns null instead of throwing when it refuses a world, which would
        // otherwise surface much later as a null map world inside a lifecycle hook.
        Validate.notNull(world, "Bukkit refused to create world '%s'", worldName);
        var gameWorld = new BaseWorld(world, new BuildWorldState());
        arena.getMaps().put(worldName, gameWorld);
        arena.addWorld(world);
        log.info("Loaded world {}", worldName);

        log.info("Loading structures for {}", worldName);
        var gameMap = arena.getGameMap();
        var mapData = gameMap.getData();

        var gameScheme = getGameScheme(mapData.getSchemeData().getPath());
        gameMap.setScheme(gameScheme);
        for (var structure : gameMap.getSourceStructures()) {
            initializeStructure(arena, gameMap, structure, offset);
        }
        log.info("Loaded structures for {}", worldName);
    }

    /**
     * Loads the arena's map world. Either the world and its structures come up and the arena is
     * brought online, or the arena is dropped - there is no third outcome, because every failure
     * below ends the map wait that {@code ArenaIdlePolicy} otherwise holds open.
     */
    public void loadMap(GameSCPArena arena,
                        String worldName,
                        Vector offset) {
        // The load runs on a later tick than the reply, so the arena can be closed in between - by
        // the map wait cap, or by an earlier bad reply. Loading into a closed arena would leak: its
        // world cleanup has already run, and no terminate event will fire again to stop the
        // structures. It also rejects a duplicate reply, should one arrive.
        if (arena.isClosed() || arena.getLoadingState() != LoadingState.LOADING_MAP) {
            log.warn("Discarded map '{}' for arena {}: the arena is not waiting for a map any more"
                            + " (closed: {})", worldName, arena.getId(), arena.isClosed());
            return;
        }
        // Path.of throws NullPointerException, not InvalidPathException, for a null name, so a reply
        // that carries no world name has to be turned away here rather than by the path check below.
        if (worldName == null) {
            log.error("Refusing to load a world for arena {}: the load reply carried no world name."
                            + " NO world was loaded and NO world was generated, and the arena is dropped.",
                    arena.getId());
            giveUpWaitingForMap(arena);
            return;
        }
        // The name arrives over the network, so it is checked before it is resolved: Bukkit resolves
        // it as new File(getWorldContainer(), name) and java.io.File APPENDS an absolute child, so
        // "/etc" or "../x" would make the two resolvers disagree and this validator would judge a
        // DIFFERENT directory than the one Bukkit loads (it could pass while Bukkit still fabricates
        // a world). The check is load-bearing, so the two must not be allowed to diverge.
        Path relative;
        try {
            relative = Path.of(worldName);
        } catch (InvalidPathException e) {
            // A malformed name straight off the socket would otherwise throw out of the listener.
            log.error("Refusing to load world '{}' for arena {}: the name is not a usable path ({})."
                            + " NO world was loaded and NO world was generated, and the arena is dropped.",
                    worldName, arena.getId(), e.getReason());
            giveUpWaitingForMap(arena);
            return;
        }
        if (relative.isAbsolute() || relative.normalize().startsWith("..")) {
            log.error("Refusing to load world '{}' for arena {}: the name is not relative to the world"
                            + " container, so it cannot be validated against it. NO world was loaded and"
                            + " NO world was generated, and the arena is dropped.",
                    worldName, arena.getId());
            giveUpWaitingForMap(arena);
            return;
        }
        // The container is the default "." here, so it MUST be resolved before the folder is checked:
        // a relative path in the log would not tell anyone which folder on disk is broken. Bukkit
        // silently fabricates a brand new vanilla world when the folder is missing or has no
        // level.dat, so the folder is judged BEFORE createWorld and a broken one aborts the load.
        var worldDir = Bukkit.getWorldContainer().toPath().toAbsolutePath().normalize()
                .resolve(relative.normalize());
        var problems = WorldFolder.validate(worldDir);
        if (!problems.isEmpty()) {
            log.error("Refusing to load world '{}' for arena {}: the world folder '{}' is not a usable"
                            + " Minecraft world ({}). The map world was NOT loaded and NO world was"
                            + " generated, and the arena is dropped.",
                    worldName, arena.getId(), worldDir, String.join("; ", problems));
            giveUpWaitingForMap(arena);
            return;
        }
        try {
            loadMapWorld(arena, worldName, offset);
        } catch (Exception e) {
            log.error("Failed to load world '{}' for arena {}: {}. NO map world is available, and the"
                            + " arena is dropped.",
                    worldName, arena.getId(), e.toString(), e);
            giveUpWaitingForMap(arena);
            return;
        }
        // The world is up, so the arena is only dropped if it cannot be brought online. Reported apart
        // from a bad map world above, because that is what it is: the world loaded, a lifecycle did not.
        try {
            lifecycleManager.onMapLoaded(arena);
        } catch (Exception e) {
            log.error("Loaded world '{}' for arena {} but failed to bring the arena online: {}. The"
                            + " arena is dropped.",
                    worldName, arena.getId(), e.toString(), e);
            giveUpWaitingForMap(arena);
        }
    }

    @NotNull
    public GameMap getGameMap(Player player) {
        var arena = (GameSCPArena) arenaController.getArenaByPlayer(player.getUniqueId());
        if (arena == null) {
            throw new IllegalStateException("Arena not found");
        }
        return arena.getGameMap();
    }

    @Nullable
    public <T extends MapStructure<?>> T getStructure(Player player, int hash) {
        return getGameMap(player).getStructure(hash);
    }

    @Nullable
    public <T extends MapStructure<?>> T getStructure(Player player, Block block) {
        return getGameMap(player).getStructure(block);
    }

    @Nullable
    public <T extends MapStructure<?>> T getStructure(Player player, Block block, BlockFace face) {
        return getGameMap(player).getStructure(block, face);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends MapStructure<?>> T getStructure(Player player) {
        var gameMap = getGameMap(player);
        var playerLoc = player.getLocation().toVector();

        for (var structure : gameMap.getStructures()) {
            var loc1 = structure.getMinLoc().toVector();
            var loc2 = structure.getMaxLoc().toVector();
            var isInside = playerLoc.isInAABB(loc1, loc2);
            if (isInside) return (T) structure;
        }

        return null;
    }

    @Nullable
    public String getScheme(Player player) {
        var gameMap = getGameMap(player);
        var playerLoc = player.getLocation().toVector();

        var config = gameMap.getScheme();
        for (var e : config.getSchemes().entrySet()) {
            var key = e.getKey();
            var value = e.getValue();
            var p1 = value.getPos1();
            var p2 = value.getPos2();

            var loc1 = WorldUtil.getMin(p1, p2);
            var loc2 = WorldUtil.getMax(p1, p2);
            var isInside = playerLoc.isInAABB(loc1, loc2);
            if (isInside) return key;
        }

        return null;
    }

}
