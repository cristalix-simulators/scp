package dev.matswuuu.scp.map;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.LifecycleManager;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.role.reborn.RebornService;
import dev.matswuuu.scp.arena.SCPArena;
import dev.matswuuu.scp.map.packet.LoadGameMapPackage;
import dev.matswuuu.scp.map.packet.RequestLoadGameMapPackage;
import dev.matswuuu.scp.map.structure.GameMap;
import dev.matswuuu.scp.map.structure.MapStructure;
import dev.matswuuu.scp.util.WorldUtil;
import dev.matswuuu.world.BaseWorld;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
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
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.util.UtilWorld;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GameSCPMapService extends SCPMapService {

    RebornService rebornService;
    IArenaController<IArena> arenaController;
    ISocketClient socketClient;
    LifecycleManager lifecycleManager;

    public GameSCPMapService(ObjectMapper objectMapper,
                             IMapService mapService,
                             RebornService rebornService,
                             IArenaController<IArena> arenaController,
                             ISocketClient socketClient,
                             LifecycleManager lifecycleManager,
                             Plugin plugin) {
        super(objectMapper, mapService);
        this.rebornService = rebornService;
        this.arenaController = arenaController;
        this.socketClient = socketClient;
        this.lifecycleManager = lifecycleManager;

        init();
        socketClient.registerCapabilities(
                Capability.builder()
                        .className(LoadGameMapPackage.class.getName())
                        .notification(true)
                        .build()
        );
        socketClient.addListener(LoadGameMapPackage.class, (_, packet) -> {
            var arenaId = packet.getArenaId();
            var worldName = packet.getWorldName();
            var offset = packet.getOffset();
            Bukkit.getScheduler().runTask(plugin, () -> loadMap(arenaId, worldName, offset));
        });
    }

    public void updatePlayerStructures() {
        for (var arena : arenaController.getActiveArenas()) {
            var scpArena = (GameSCPArena) arena;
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
    }

    public void init() {
        try {
            UtilWorld.createWorld(null, GameSCPArena.DEFAULT_WORLD, false, false);
            WorldUtil.disableWorld("world");
            FileUtils.deleteDirectory(new File(Bukkit.getWorldContainer(), "world"));
            FileUtils.deleteDirectory(new File(Bukkit.getWorldContainer(), "arena"));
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
        structure.init(scheme, arena);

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
                arena.getId(), jsonMap, worldPath, targetPos);
        socketClient.write(packet);
    }

    public void loadMap(UUID arenaId,
                        String worldName,
                        Vector offset) {
        var arena = (GameSCPArena) arenaController.getActiveArenas().stream()
                .filter(a -> a.getData().getId().equals(arenaId))
                .findFirst()
                .orElse(null);
        if (arena == null) return;

        var world = Bukkit.createWorld(new WorldCreator("arena/" + worldName));
        var gameWorld = new BaseWorld(world, new BuildWorldState());
        arena.getMaps().put(worldName, gameWorld);

        var gameMap = arena.getGameMap();
        var mapData = gameMap.getData();

        var gameScheme = getGameScheme(mapData.getSchemeData().getPath());
        gameMap.setScheme(gameScheme);
        for (var structure : gameMap.getSourceStructures()) {
            initializeStructure(arena, gameMap, structure, offset);
        }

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
