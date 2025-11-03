package dev.matswuuu.scp.game.map;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.plugin.arena.SCPArena;
import dev.matswuuu.scp.plugin.map.SCPMapService;
import dev.matswuuu.scp.plugin.map.packet.LoadGameMapPackage;
import dev.matswuuu.scp.plugin.map.structure.GameMap;
import dev.matswuuu.scp.plugin.map.structure.MapStructure;
import dev.matswuuu.scp.game.map.item.MapItemService;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.WorldCreator;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spigotmc.AsyncCatcher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.util.UtilWorld;

import java.io.File;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GameSCPMapService extends SCPMapService {

    MapItemService mapItemService;
    ISocketClient socketClient;
    SprukkitArenaController<SprukkitArena> arenaController;

    public GameSCPMapService(ObjectMapper objectMapper,
                             IMapService mapService,
                             MapItemService mapItemService,
                             ISocketClient socketClient,
                             SprukkitArenaController<SprukkitArena> arenaController) {
        super(objectMapper, mapService);
        this.mapItemService = mapItemService;
        this.socketClient = socketClient;
        this.arenaController = arenaController;
    }


    @Async
    public CompletableFuture<GameMap> loadMap(SCPArena arena, GameMap gameMap, Location targetLocation) {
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
            var structureMap = gameMap.getStructureMap();

            for (var structure : gameMap.getStructures()) {
                structure.getPos().add(offset.toBlockVector());

                var schemeId = structure.getSchemeId();
                var scheme = schemeMap.get(schemeId);
                Assert.notNull(scheme, "Scheme with id '%s' not found".formatted(schemeId));
                structure.init(scheme, arena);

                var sourcePivot = WorldUtil.getLocation(sourceWorld, scheme.getPivot());
                var sourceLoc1 = WorldUtil.getLocation(sourceWorld, scheme.getPos1());
                var sourceLoc2 = WorldUtil.getLocation(sourceWorld, scheme.getPos2());

                var targetLoc = structure.getLocation();
                WorldUtil.copyBlocks(sourceLoc1, sourceLoc2, sourcePivot, targetLoc);

                mapItemService.spawnItems(structure);

                structure.getHashes().iterator().forEachRemaining(hash -> structureMap.put(hash, structure));
            }

            var end = System.currentTimeMillis();
            log.info("Loaded map in {} ms", end - start);
            AsyncCatcher.enabled = true;

            return gameMap;
        });
    }

//    public CompletableFuture<GameMap> loadMap(SCPArena arena, GameMap gameMap, Location targetLocation) {
//        var mapData = gameMap.getData();
//        var gameScheme = getGameScheme(mapData.getSchemeData().getPath());
//        gameMap.setScheme(gameScheme);
//
//        var offset = targetLocation.toVector();
//        var schemeMap = gameScheme.getSchemes();
//        var structureMap = gameMap.getStructureMap();
//
//        for (var structure : gameMap.getStructures()) {
//            structure.getPos().add(offset.toBlockVector());
//
//            var schemeId = structure.getSchemeId();
//            var scheme = schemeMap.get(schemeId);
//            Assert.notNull(scheme, "Scheme with id '%s' not found".formatted(schemeId));
//            structure.init(scheme, arena);
//
//            mapItemService.spawnItems(structure);
//            structure.getHashes().forEach(hash -> structureMap.put(hash, structure));
//        }
//
//        var mapPath = mapData.getPath();
//        var targetPos = targetLocation.toVector();
//        var worldPath = targetLocation.getWorld().getWorldFolder().getAbsolutePath();
//        var packet = new LoadGameMapPackage(mapPath, worldPath, targetPos);
//        return socketClient.<LoadGameMapPackage>writeAndAwaitResponse(packet).thenApply(response -> {
//            System.out.println(System.currentTimeMillis());
//            var worldName = response.getWorldName();
//            var world = UtilWorld.createWorld(null, worldName, false, false);
//
//            Bukkit.getOnlinePlayers().forEach(player -> player.teleport(world.getSpawnLocation()));
//
//            return gameMap;
//        });
//    }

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
