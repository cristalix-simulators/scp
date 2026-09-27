package dev.matswuuu.scp.map;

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
import java.util.Arrays;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GameSCPMapService extends SCPMapService implements GameLifecycle {

    private static final String NAMESPACE = System.getenv("SCP_NAMESPACE");

    @Setter
    @NonFinal RebornService rebornService;
    IArenaController<IArena> arenaController;
    ISocketClient socketClient;
    @Setter
    @NonFinal LifecycleManager lifecycleManager;
    @Setter
    @NonFinal GameService gameService;

    public GameSCPMapService(ObjectMapper objectMapper,
                             IMapService mapService,
                             IArenaController<IArena> arenaController,
                             ISocketClient socketClient) {
        super(objectMapper, mapService);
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

            var arena = (GameSCPArena) arenaController.getActiveArenas().stream()
                    .filter(a -> a.getData().getId().equals(packet.getArenaId()))
                    .findFirst()
                    .orElse(null);
            if (arena == null) {
                log.warn("Discarded map '{}' for arena {}: no active arena matched the load reply",
                        worldName, packet.getArenaId());
                return;
            }

            arena.getContext().after(_ -> loadMap(arena, worldName, offset));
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

        log.info("Requesting map generation");
    }

    public void loadMap(GameSCPArena arena,
                        String worldName,
                        Vector offset) {
        String fullPath = worldName;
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
                            + " NO world was loaded and NO world was generated.",
                    worldName, arena.getId(), e.getReason());
            return;
        }
        if (relative.isAbsolute() || relative.normalize().startsWith("..")) {
            log.error("Refusing to load world '{}' for arena {}: the name is not relative to the world"
                            + " container, so it cannot be validated against it. NO world was loaded and"
                            + " NO world was generated.",
                    worldName, arena.getId());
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
                            + " Minecraft world ({}). The map world was NOT loaded and NO world was generated,"
                            + " the arena is left waiting for a map.",
                    fullPath, arena.getId(), worldDir, String.join("; ", problems));
            return;
        }
        log.info("Loading world {}", fullPath);
        var world = Bukkit.createWorld(new WorldCreator(fullPath));
        var gameWorld = new BaseWorld(world, new BuildWorldState());
        arena.getMaps().put(worldName, gameWorld);
        arena.addWorld(world);
        log.info("Loaded world {}", fullPath);

        log.info("Loading structures for {}", fullPath);
        var gameMap = arena.getGameMap();
        var mapData = gameMap.getData();

        var gameScheme = getGameScheme(mapData.getSchemeData().getPath());
        gameMap.setScheme(gameScheme);
        for (var structure : gameMap.getSourceStructures()) {
            initializeStructure(arena, gameMap, structure, offset);
        }
        log.info("Loaded structures for {}", fullPath);

        lifecycleManager.onMapLoaded(arena);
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
