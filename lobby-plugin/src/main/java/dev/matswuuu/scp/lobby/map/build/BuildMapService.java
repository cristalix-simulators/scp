package dev.matswuuu.scp.lobby.map.build;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalListener;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.lobby.map.build.data.BuildMapData;
import dev.matswuuu.scp.lobby.map.build.selection.SchemeSelectionMenu;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.map.build.payload.BuildStructurePreviewPayload;
import dev.matswuuu.scp.plugin.map.MapSchemeData;
import dev.matswuuu.scp.plugin.map.SCPMapService;
import dev.matswuuu.scp.plugin.map.scheme.GameScheme;
import dev.matswuuu.scp.util.Pos;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.StructureUtil;
import dev.matswuuu.scp.plugin.map.scheme.MapScheme;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.WorldUtil;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.keybinding.data.KeyBinding;
import lombok.AccessLevel;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.util.UtilWorld;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@EnableConfigurationProperties(BuildMapProperties.class)
@Slf4j
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BuildMapService extends SCPMapService {

    Map<UUID, PlayerBuildData> playerDataMap = new HashMap<>();
    Cache<String, GameScheme> schemeCache = CacheBuilder.newBuilder()
            .expireAfterAccess(1, TimeUnit.HOURS)
            .removalListener((RemovalListener<String, GameScheme>) notification ->
                    unloadCachedScheme(notification.getValue()))
            .build();
    MessageService messageService;
    SchemeSelectionMenu schemeSelectionMenu;
    Wada wada;

    public BuildMapService(ObjectMapper objectMapper,
                           IMapService mapService,
                           MessageService messageService,
                           SchemeSelectionMenu schemeSelectionMenu,
                           Wada wada) {
        super(objectMapper, mapService);
        this.messageService = messageService;
        this.schemeSelectionMenu = schemeSelectionMenu;
        this.wada = wada;
    }

    @SneakyThrows
    @BukkitSync
    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.SECONDS)
    public void updateWorlds() {
        playerDataMap.entrySet().removeIf(e -> {
            var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(e.getKey());
            var playerData = e.getValue();

            var world = playerData.getWorld();
            if (gamePlayer == null || world.getPlayerCount() == 0) {
                invalidateMap(playerData);
                return true;
            }

            saveMap(gamePlayer, playerData);
            var cachedScheme = schemeCache.getIfPresent(playerData.getSchemeUrl());
            if (cachedScheme == null) {
                schemeCache.put(playerData.getSchemeUrl(), playerData.getScheme());
            }
            var scheme = playerData.getScheme();
            touchTmpMap(scheme.getMapGroup(), scheme.getMapName());

            return false;
        });
        schemeCache.cleanUp();
    }

    private void unloadCachedScheme(GameScheme scheme) {
        if (scheme == null || scheme.getWorld() == null) return;

        var active = playerDataMap.values().stream()
                .anyMatch(playerData -> playerData.getScheme() == scheme);
        if (active) return;

        unloadTmpMap(scheme.getMapGroup(), scheme.getMapName(), scheme.getWorld());
        scheme.setWorld(null);
    }

    private KeyBinding[] getKeybindings() {
        var category = "SCP";
        var rotateKey = KeyBinding.builder()
                .defaultKey(47) // V
                .category(category)
                .description(SCPi18n.SCP_MAP_BUILD_KEYBINDING_ROTATE)
                .build();
        var freezeKey = KeyBinding.builder()
                .defaultKey(36) // J
                .category(category)
                .description(SCPi18n.SCP_MAP_BUILD_KEYBINDING_FREEZE)
                .onPlayerPressed((player, keybinding) -> {
                    if (keybinding.getDescription().equals(SCPi18n.SCP_MAP_BUILD_KEYBINDING_FREEZE)) {
                        wada.getKeyBindingManager().setDescription(keybinding, SCPi18n.SCP_MAP_BUILD_KEYBINDING_UNFREEZE, player);
                    } else {
                        wada.getKeyBindingManager().setDescription(keybinding, SCPi18n.SCP_MAP_BUILD_KEYBINDING_FREEZE, player);
                    }
                })
                .build();
        var placeKey = KeyBinding.builder()
                .defaultKey(35) // H
                .category(category)
                .description(SCPi18n.SCP_MAP_BUILD_KEYBINDING_PLACE)
                .build();
        var selectionModeKey = KeyBinding.builder()
                .defaultKey(49) // N
                .category(category)
                .description(SCPi18n.SCP_MAP_BUILD_KEYBINDING_SELECTION_MODE)
                .build();
        var menuKey = KeyBinding.builder()
                .defaultKey(50) // M
                .category(category)
                .description(SCPi18n.SCP_MAP_BUILD_KEYBINDING_MENU)
                .onPlayerPressed((player, _) ->
                        schemeSelectionMenu.open(player, getPlayerData(player)))
                .build();

        return new KeyBinding[]{rotateKey, freezeKey, placeKey, selectionModeKey, menuKey};
    }

    private Set<Pos> getSchemeBlocks(World world, MapScheme scheme) {
        var pivot = scheme.getPivot();
        var pos1 = scheme.getPos1();
        var pos2 = scheme.getPos2();
        var minLocation = WorldUtil.getLocation(world, WorldUtil.getMin(pos1, pos2));
        var maxLocation = WorldUtil.getLocation(world, WorldUtil.getMax(pos1, pos2));
        return BlockUtils.getVolume(minLocation, maxLocation).stream()
                .filter(location -> location.getBlock().getType() != Material.AIR)
                .map(location -> location.subtract(pivot).toVector())
                .map(vector -> new Pos(vector.getBlockX(), vector.getBlockY(), vector.getBlockZ()))
                .collect(Collectors.toSet());
    }

    private void initializeWorld(Player player,
                                 BuildMapData buildMapData,
                                 PlayerBuildData playerData,
                                 GameScheme scheme) {
        var mapWorld = playerData.getWorld();
        playerData.setScheme(scheme);
        playerDataMap.put(player.getUniqueId(), playerData);

        player.teleport(mapWorld.getSpawnLocation());
        player.setAllowFlight(true);
        player.setFlying(true);

        wada.getKeyBindingManager().add(player, getKeybindings());

        var sourceWorld = playerData.getScheme().getWorld();
        for (var structure : buildMapData.getStructures()) {
            var pos = structure.getPos();
            var rotation = structure.getRotation();
            var schemeId = structure.getSchemeId();
            var s = scheme.getSchemes().get(schemeId);
            placeStructure(sourceWorld, mapWorld, pos, rotation, s);
        }
    }

    private CompletableFuture<GameScheme> loadScheme(String schemeUrl) {
        var scheme = getGameScheme(schemeUrl);
        schemeCache.put(schemeUrl, scheme);
        return loadTmpMap(scheme.getMapGroup(), scheme.getMapName(), loadedMap -> {
            var sourceWorld = loadedMap.getWorld();
            scheme.setWorld(sourceWorld);

            for (var e : scheme.getSchemes().entrySet()) {
                var schemeId = e.getKey();
                var s = e.getValue();
                s.setId(schemeId);
                var blocks = getSchemeBlocks(sourceWorld, s);
                s.setOccupiedBlocks(blocks);
            }

            return scheme;
        });
    }

    public MapSchemeData getSchemeData(String schemeUrl) {
        var schemeData = new MapSchemeData();
        schemeData.setPath(schemeUrl);
        return schemeData;
    }

    public void loadMap(SCPGamePlayer gamePlayer, BuildMapData mapData) {
        if (playerDataMap.containsKey(gamePlayer.getId())) return;

        var schemeUrl = mapData.getSchemeUrl();

        var player = gamePlayer.getPlayer();
        var mapWorld = UtilWorld.createWorld(null, player.getName());
        var playerData = new PlayerBuildData(mapData.getId());
        playerData.setWorld(mapWorld);
        playerData.setSchemeUrl(schemeUrl);

        var cachedScheme = schemeCache.getIfPresent(schemeUrl);
        if (cachedScheme == null) {
            loadScheme(schemeUrl).thenAccept(scheme ->
                    initializeWorld(player, mapData, playerData, scheme));
        } else {
            initializeWorld(player, mapData, playerData, cachedScheme);
        }
    }

    public BuildMapData creteMap(MapSchemeData schemeData) {
        var buildMapData = new BuildMapData();
        buildMapData.setSchemeUrl(schemeData.getPath());
        return buildMapData;
    }

    private void saveMap(SCPGamePlayer gamePlayer,
                         PlayerBuildData playerData) {
        var buildProfile = gamePlayer.getBuildProfile();
        var mapId = playerData.getMapId();
        var buildMapData = buildProfile.getMaps().get(mapId);
        buildMapData.setLastEditTime(System.currentTimeMillis());
        buildMapData.setStructures(playerData.getStructures());
    }

    @SneakyThrows
    public void invalidateMap(PlayerBuildData playerData) {
        WorldUtil.unloadWorld(playerData.getWorld());
    }

    public PlayerBuildData getPlayerData(Player player) {
        return playerDataMap.get(player.getUniqueId());
    }

    public void selectScheme(Player player, String schemeId) {
        var playerData = getPlayerData(player);
        var scheme = playerData.getScheme().getSchemes().get(schemeId);
        playerData.setCurrentScheme(scheme);

        var schemeBlocks = scheme.getOccupiedBlocks();
        var payload = new BuildStructurePreviewPayload(schemeId, schemeBlocks);
        messageService.send(player, SCPChannel.BUILD_STRUCTURE_PREVIEW,
                payload, JsonMessageSerializer.class);
    }

    private void placeStructure(World sourceWorld,
                                World targetWorld,
                                Pos pos,
                                int rotation,
                                MapScheme scheme) {
        var vector = new Vector(pos.getX(), pos.getY(), pos.getZ());
        var targetLoc = WorldUtil.getLocation(targetWorld, vector,
                WorldUtil.getYawDirection(WorldUtil.normalizeYaw(rotation)));
        placeStructure(sourceWorld, scheme, targetLoc);
    }

    @Cooldown(id = "place-structure", value = 2)
    public void placeStructure(Player player, Pos pos, int rotation) {
        var playerData = getPlayerData(player);
        var scheme = playerData.getCurrentScheme();

        var schemeBlocks = scheme.getOccupiedBlocks();
        var structureBlocks = StructureUtil.getPreviewBlocks(schemeBlocks, pos, rotation);
        var placedBlocks = playerData.getPlacedBlocks();
        var canPlace = StructureUtil.canPlace(placedBlocks, structureBlocks);
        if (!canPlace) return;

        var sourceWorld = playerData.getScheme().getWorld();
        var mapWorld = playerData.getWorld();
        placeStructure(sourceWorld, mapWorld, pos, rotation, scheme);

        var structure = new BuildStructure();
        structure.setSchemeId(scheme.getId());
        structure.setType(scheme.getObjectType());
        structure.setPos(pos);
        structure.setRotation(rotation);
        structure.setBlocks(structureBlocks);
        playerData.getStructures().add(structure);
    }

}
