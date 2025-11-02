package dev.matswuuu.scp.game.map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.map.annotation.MetadataValue;
import dev.matswuuu.scp.game.map.annotation.StructureType;
import dev.matswuuu.scp.game.map.configuration.scheme.GameScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.MapScheme;
import dev.matswuuu.scp.game.map.configuration.structure.GameMap;
import dev.matswuuu.scp.game.map.configuration.structure.MapStructure;
import dev.matswuuu.scp.game.map.item.MapItemService;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spigotmc.AsyncCatcher;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.function.ThrowingFunction;
import ru.cristalix.core.map.BukkitWorldLoader;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.map.LoadedMap;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameMapService {

    private static final String CLASSPATH = "classpath";
    private static final String HTTPS = "https";
    private static final String HTTP = "http";

    Map<String, LoadedMap<World>> loadedMaps = new HashMap<>();
    MapItemService mapItemService;
    IMapService mapService;
    @Lazy
    SprukkitArenaController<SprukkitArena> arenaController;
    ObjectMapper objectMapper;

    @SneakyThrows
    private <T> T load(String path, Class<T> type) {
        var protocol = path.substring(0, path.indexOf(":"));
        switch (protocol) {
            case HTTPS, HTTP -> {
                // Change http to https
                path = path.replaceAll("(?i)\\bhttp://", "https://");
                var uri = URI.create(path).normalize();
                var host = uri.getHost();

                if (!host.equals("tmpfiles.org")) {
                    throw new SecurityException("Access to this host is not allowed");
                }

                var addresses = InetAddress.getAllByName(host);
                for (var address : addresses) {
                    if (address.isAnyLocalAddress() ||
                            address.isLoopbackAddress() ||
                            address.isSiteLocalAddress() ||
                            address.isLinkLocalAddress() ||
                            address.isMulticastAddress()) {
                        throw new SecurityException("SSRF protection: internal or unsafe IPs not allowed");
                    }
                }
                return objectMapper.readValue(uri.toURL(), type);
            }
            case CLASSPATH -> {
                path = path.replace(CLASSPATH, "").substring(3);
                if (!path.startsWith("/")) path = "/" + path;

                var is = GameMapService.class.getResourceAsStream(path);
                Assert.notNull(is, "no resource with path '%s'".formatted(path));

                return objectMapper.readValue(is, type);
            }
        }

        throw new IllegalArgumentException("%s is not a valid path".formatted(path));
    }

    private <T> CompletableFuture<T> loadTmpMap(String mapGroup, String mapName,
                                                ThrowingFunction<LoadedMap<World>, T> function) {
        log.info("Loading temporal map {}:{}", mapGroup, mapName);

        var key = mapGroup + mapName;
        CompletableFuture<LoadedMap<World>> future;
        if (loadedMaps.containsKey(key)) {
            future = CompletableFuture.completedFuture(loadedMaps.get(key));
        } else {
            var map = mapService.getAllMapsByGameTypeAndMapName(mapGroup, mapName).orElseThrow(() ->
                    new IllegalArgumentException("No map found with group '%s' and name '%s'".formatted(mapGroup, mapName)));

            future = mapService.loadMap(map.getLatest(), BukkitWorldLoader.INSTANCE).thenApply(loadedMap -> {
                loadedMaps.put(key, loadedMap);
                return loadedMap;
            });
        }

        return future.thenApply(loadedMap -> {
            try {
                return function.applyWithException(loadedMap);
            } catch (Exception e) {
                log.error("Error while loading temporal map {}:{}", mapGroup, mapName, e);
                throw new RuntimeException(e);
            }
        });
    }

    public GameScheme getGameScheme(String path) {
        return load(path, GameScheme.class);
    }

    public GameMap getGameMap(String path) {
        var gameMap = load(path, GameMap.class);
        gameMap.getData().setPath(path);
        return gameMap;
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

            var allBlocks = new HashSet<Block>();
            for (var layer : gameMap.getLayers()) {
                for (var structure : layer.getStructures()) {
                    structure.getPos().add(offset.toBlockVector());

                    var schemeId = structure.getSchemeId();
                    var scheme = schemeMap.get(schemeId);
                    Assert.notNull(scheme, "Scheme with id '%s' not found".formatted(schemeId));
                    structure.init(scheme, arena);

                    var sourcePivot = WorldUtil.getLocation(sourceWorld, scheme.getPivot());
                    var sourceLoc1 = WorldUtil.getLocation(sourceWorld, scheme.getPos1());
                    var sourceLoc2 = WorldUtil.getLocation(sourceWorld, scheme.getPos2());

                    var targetLoc = structure.getLocation();
                    var copiedBlocks = WorldUtil.copyBlocks(sourceLoc1, sourceLoc2, sourcePivot, targetLoc);

                    mapItemService.spawnItems(structure);

                    if (!scheme.isAllowIntersection()) {
                        if (!Collections.disjoint(allBlocks, copiedBlocks)) {
//                            throw new IllegalStateException(
//                                    "Structure intersects another one: %s (%s)".formatted(schemeId, structure.getPos()));
                        }
                        allBlocks.addAll(copiedBlocks);
                    }

                    structure.getHashes().iterator().forEachRemaining(hash -> structureMap.put(hash, structure));
                }
            }

            var end = System.currentTimeMillis();
            log.info("Loaded map in {} ms", end - start);
            AsyncCatcher.enabled = true;

            return gameMap;
        });
    }

    private List<String> getMetadataFields(Class<? extends MapScheme> schemeClass) {
        var annotation = schemeClass.getAnnotation(StructureType.class);
        Assert.notNull(annotation, "@StructureType is not present on %s".formatted(schemeClass));

        var targetStructureType = annotation.value();
        return Arrays.stream(FieldUtils.getFieldsWithAnnotation(targetStructureType, MetadataValue.class))
                .map(Field::getName)
                .toList();
    }

    @Async
    public CompletableFuture<String> exportScheme(String schemeConfig) {
        var start = System.currentTimeMillis();

        var config = getGameScheme(schemeConfig);
        var mapGroup = config.getMapGroup();
        var mapName = config.getMapName();

        return loadTmpMap(mapGroup, mapName, loadedMap -> {
            var world = loadedMap.getWorld();
            var map = new HashMap<String, MapScheme>();

            for (var e : config.getSchemes().entrySet()) {
                var id = e.getKey();
                var scheme = e.getValue();
                var pivot = scheme.getPivot();

                var pos1 = scheme.getPos1();
                var pos2 = scheme.getPos2();
                var minY = Math.min(pos1.getY(), pos2.getY());
                var maxY = Math.max(pos1.getY(), pos2.getY());

                var min = pos1.clone();
                min.setY(minY);
                var max = pos2.clone();
                max.setY(maxY);

                var minLocation = new Location(world, min.getX(), min.getY(), min.getZ());
                var maxLocation = new Location(world, max.getX(), max.getY(), max.getZ());

                var occupiedBlocks = BlockUtils.getVolume(minLocation, maxLocation).stream()
                        .filter(location -> location.getBlock().getType() != Material.AIR)
                        .map(location -> location.subtract(pivot).toVector())
                        .collect(Collectors.toSet());
                Assert.notEmpty(occupiedBlocks, "No occupied blocks for scheme with id '%s'".formatted(id));

                var metadataFields = getMetadataFields(scheme.getClass());
                scheme.setOccupiedBlocks(occupiedBlocks);
                scheme.setMetadataFields(metadataFields);

                map.put(id, scheme);
            }

            // Use writer with specified type to include 'type' property in json
            var writer = objectMapper.writerFor(new TypeReference<Map<String, MapScheme>>() {});
            var tmpFile = Files.createTempFile("scp-scheme", ".json");
            writer.writeValue(tmpFile.toFile(), map);

            var boundary = "-----011000010111000001101001";
            var byteArrayOutputStream = new ByteArrayOutputStream();
            var writerStream = new PrintWriter(new OutputStreamWriter(byteArrayOutputStream, StandardCharsets.UTF_8), true);

            writerStream.printf("--%s\r\n", boundary);
            writerStream.printf("Content-Disposition: form-data; name=\"file\"; filename=\"%s\"\r\n", tmpFile.getFileName());
            writerStream.print("Content-Type: application/json\r\n\r\n");
            writerStream.flush();

            Files.copy(tmpFile, byteArrayOutputStream);

            writerStream.printf("\r\n--%s--\r\n", boundary);
            writerStream.flush();

            var request = HttpRequest.newBuilder()
                    .uri(URI.create("https://tmpfiles.org/api/v1/upload"))
                    .header("Content-Type", "multipart/form-data; boundary=%s".formatted(boundary))
                    .POST(HttpRequest.BodyPublishers.ofByteArray(byteArrayOutputStream.toByteArray()))
                    .build();

            try (var client = HttpClient.newHttpClient()) {
                var response = client.send(request, HttpResponse.BodyHandlers.ofString());

                var end = System.currentTimeMillis();
                log.info("Exported map {} in {} ms", schemeConfig, end - start);

                var json = objectMapper.readTree(response.body());
                return json.get("data").get("url").asText().replace(".org/", ".org/dl/");
            }
        });
    }

    @NotNull
    private GameMap getGameMap(Player player) {
        var arena = (SCPArena) arenaController.getArenaByPlayer(player.getUniqueId());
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
