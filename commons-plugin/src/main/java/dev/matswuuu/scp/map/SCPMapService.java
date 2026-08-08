package dev.matswuuu.scp.map;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import dev.matswuuu.scp.map.annotation.MetadataValue;
import dev.matswuuu.scp.map.annotation.StructureType;
import dev.matswuuu.scp.map.scheme.GameScheme;
import dev.matswuuu.scp.map.scheme.MapScheme;
import dev.matswuuu.scp.map.structure.GameMap;
import dev.matswuuu.scp.util.BlockUtils;
import dev.matswuuu.scp.util.Pos;
import dev.matswuuu.scp.util.ThrowingFunction;
import dev.matswuuu.scp.util.WorldUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.map.BukkitWorldLoader;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.map.LoadedMap;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCPMapService {

    private static final String CLASSPATH = "classpath";
    private static final String HTTPS = "https";
    private static final String HTTP = "http";
    private static final long TMP_MAP_MAX_IDLE_MILLIS = TimeUnit.HOURS.toMillis(1);

    Map<String, CompletableFuture<TmpLoadedMap>> loadedMaps = new ConcurrentHashMap<>();
    ObjectMapper objectMapper;
    IMapService mapService;

    private String getTmpMapKey(String mapGroup, String mapName) {
        return mapGroup + ":" + mapName;
    }

    public GameScheme getGameScheme(String path) {
        var json = read(path);
        log.info("Scheme '{}': {}", path, new GsonBuilder().setPrettyPrinting().create().toJson(JsonParser.parseString(json)));
        return load(json, GameScheme.class);
    }

    public GameMap getGameMap(String path) {
        var json = read(path);
        var gameMap = load(json, GameMap.class);
        gameMap.getData().setPath(path);
        return gameMap;
    }

    public GameMap fromJson(String json) {
        return load(json, GameMap.class);
    }

    @SneakyThrows
    protected String read(String path) {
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
                return IOUtils.toString(uri, StandardCharsets.UTF_8);
            }
            case CLASSPATH -> {
                path = path.replace(CLASSPATH, "").substring(3);
                if (!path.startsWith("/")) path = "/" + path;

                var is = SCPMapService.class.getResourceAsStream(path);
                Validate.notNull(is, "no resource with path '%s'".formatted(path));

                return IOUtils.toString(is, StandardCharsets.UTF_8);
            }
        }

        throw new IllegalArgumentException("%s is not a valid path".formatted(path));
    }

    @SneakyThrows
    protected <T> T load(String json, Class<T> type) {
        return objectMapper.readValue(json, type);
    }

    protected void touchTmpMap(String mapGroup, String mapName) {
        var loadedMap = loadedMaps.get(getTmpMapKey(mapGroup, mapName));
        if (loadedMap != null && loadedMap.isDone() && !loadedMap.isCompletedExceptionally()) {
            loadedMap.getNow(null).touch();
        }
    }

    public <T> CompletableFuture<T> loadTmpMap(String mapGroup, String mapName,
                                               ThrowingFunction<LoadedMap<World>, T> function) {
        log.info("Loading temporal map {}:{}", mapGroup, mapName);

        var key = getTmpMapKey(mapGroup, mapName);
        var tmpMapFuture = loadedMaps.computeIfAbsent(key, _ -> {
            var map = mapService.getLatestMapByGameTypeAndMapName(mapGroup, mapName).orElseThrow(() ->
                    new IllegalArgumentException("No map found with group '%s' and name '%s'".formatted(mapGroup, mapName)));

            return mapService.loadMap(map.getLatest(), BukkitWorldLoader.INSTANCE)
                    .thenApply(TmpLoadedMap::new);
        });
        tmpMapFuture.whenComplete((_, error) -> {
            if (error != null) {
                loadedMaps.remove(key, tmpMapFuture);
            }
        });

        return tmpMapFuture.thenApply(tmpLoadedMap -> {
            tmpLoadedMap.touch();
            try {
                return function.applyWithException(tmpLoadedMap.getLoadedMap());
            } catch (Exception e) {
                log.error("Error while loading temporal map {}:{}", mapGroup, mapName, e);
                throw new RuntimeException(e);
            }
        });
    }

    protected void unloadTmpMap(String mapGroup, String mapName, World world) {
        var key = getTmpMapKey(mapGroup, mapName);
        var loadedMapFuture = loadedMaps.get(key);
        if (loadedMapFuture == null || !loadedMapFuture.isDone() || loadedMapFuture.isCompletedExceptionally()) {
            return;
        }

        var loadedMap = loadedMapFuture.getNow(null);
        var loadedWorld = loadedMap.getLoadedMap().getWorld();
        if (world != null && loadedWorld != null && !loadedWorld.getName().equals(world.getName())) {
            return;
        }

        loadedMaps.remove(key);
        if (loadedWorld != null) {
            try {
                WorldUtil.unloadWorld(loadedWorld);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

//    @BukkitScheduled(fixedRate = 10, timeUnit = TimeUnit.MINUTES)
    public void unloadIdleTmpMaps() {
        var now = System.currentTimeMillis();
        loadedMaps.entrySet().removeIf(entry -> {
            var tmpMapFuture = entry.getValue();
            if (!tmpMapFuture.isDone() || tmpMapFuture.isCompletedExceptionally()) {
                return false;
            }

            var tmpLoadedMap = tmpMapFuture.getNow(null);
            if (now - tmpLoadedMap.getLastAccess() < TMP_MAP_MAX_IDLE_MILLIS) {
                return false;
            }

            var world = tmpLoadedMap.getLoadedMap().getWorld();
            if (world != null) {
                try {
                    WorldUtil.unloadWorld(world);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            return true;
        });
    }

    private static class TmpLoadedMap {

        private final LoadedMap<World> loadedMap;
        private long lastAccess = System.currentTimeMillis();

        private TmpLoadedMap(LoadedMap<World> loadedMap) {
            this.loadedMap = loadedMap;
        }

        private LoadedMap<World> getLoadedMap() {
            return loadedMap;
        }

        private long getLastAccess() {
            return lastAccess;
        }

        private void touch() {
            lastAccess = System.currentTimeMillis();
        }

    }

    private List<String> getMetadataFields(Class<? extends MapScheme> schemeClass) {
        var annotation = schemeClass.getAnnotation(StructureType.class);

        var targetStructureType = annotation.value();
        return Arrays.stream(FieldUtils.getFieldsWithAnnotation(targetStructureType, MetadataValue.class))
                .map(Field::getName)
                .toList();
    }

    protected void placeStructure(World sourceWorld, MapScheme scheme, Location targetLoc) {
        var sourcePivot = WorldUtil.getLocation(sourceWorld, scheme.getPivot());
        var sourceLoc1 = WorldUtil.getLocation(sourceWorld, scheme.getPos1());
        var sourceLoc2 = WorldUtil.getLocation(sourceWorld, scheme.getPos2());
        WorldUtil.copyBlocks(sourceLoc1, sourceLoc2, sourcePivot, targetLoc);
    }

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

                if (!scheme.isEmptyBlocks()) {
                    var occupiedBlocks = BlockUtils.getVolume(minLocation, maxLocation).stream()
                            .filter(location -> location.getBlock().getType() != Material.AIR)
                            .map(location -> location.subtract(pivot).toVector())
                            .map(vector -> new Pos(vector.getBlockX(), vector.getBlockY(), vector.getBlockZ()))
                            .collect(Collectors.toSet());
                    Validate.notEmpty(occupiedBlocks, "No occupied blocks for scheme with id '%s'".formatted(id));
                    scheme.setOccupiedBlocks(occupiedBlocks);
                }

                var metadataFields = getMetadataFields(scheme.getClass());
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

}
