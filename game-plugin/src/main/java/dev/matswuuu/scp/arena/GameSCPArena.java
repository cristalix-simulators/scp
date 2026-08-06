package dev.matswuuu.scp.arena;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.scp.game.LoadingState;
import dev.matswuuu.scp.chat.ChatType;
import dev.matswuuu.scp.map.structure.GameMap;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.role.reborn.WaveRebornData;
import dev.matswuuu.world.BaseWorld;
import gg.cristalix.wada.component.multichat.data.ChatData;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.multiarena.Arena;
import ru.cristalix.core.multiarena.ArenaData;
import ru.cristalix.core.realm.RealmId;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Setter
@Getter
public class GameSCPArena extends Arena implements SCPArena {

    public static final String DEFAULT_WORLD = "default_world";

    private final Multimap<String, BaseWorld> maps = HashMultimap.create();
    private final WaveRebornData rebornData = new WaveRebornData();
    private final Map<ChatType, ChatData> chats = new EnumMap<>(ChatType.class);
    private final GameMap gameMap;
    private final long initializationTime = System.currentTimeMillis();

    private long timerStart;
    private LoadingState loadingState;

    private int waveCount;

    private boolean activatedWarhead;
    private long warheadDetonation;

    private boolean ended;

    public GameSCPArena(Plugin plugin,
                        ArenaData data,
                        GameMap gameMap) {
        super(plugin, data);
        this.gameMap = gameMap;
    }

    @Override
    public Location getSpawnLocation() {
        var defaultWorld = Bukkit.getWorld(DEFAULT_WORLD);
        return new Location(defaultWorld, 0, 256, 0);
    }

    @Override
    public UUID getId() {
        return getData().getId();
    }

    @Override
    public BaseWorld getMap() {
        return maps.values().iterator().next();
    }

    private Multimap<String, String> getWorldsSettings(JsonObject settings) {
        if (!settings.has("maps")) return HashMultimap.create();
        Map<String, Map<Integer, String>> map = GlobalSerializers.fromJson(settings.get("maps"),
                new TypeToken<Map<String, Map<Integer, String>>>(){}.getType());

        var multimap = HashMultimap.<String, String>create();
        for (var e : map.entrySet()) {
            var group = e.getKey();
            var maps = e.getValue().values();
            multimap.putAll(group, maps);
        }

        return multimap;
    }

    private Multimap<String, BaseWorld> loadWorlds(Multimap<String, String> worldSettings) {
        var worldMaps = HashMultimap.<String, BaseWorld>create();

        for (var e : worldSettings.entries()) {
            var mapType = e.getKey();
            var mapName = e.getValue();
            BaseWorld map = BaseWorld.loadLatest(IMapService.get(), mapType, mapName).join();
            worldMaps.put(mapType, map);
        }

        return worldMaps;
    }

    @Override
    public void initialize() {
        var settings = getData().getInfo().getSettings();
        var worlds = loadWorlds(getWorldsSettings(settings));
        maps.putAll(worlds);
        worlds.values().forEach(map -> addWorld(map.getWorld()));
    }

    public Collection<SCPSessionPlayer> getSCPPlayers() {
        return getPlayers().stream()
                .map(Player::getBungeePlayer)
                .filter(SCPSessionPlayer.class::isInstance)
                .map(SCPSessionPlayer.class::cast)
                .collect(Collectors.toSet());
    }

    public RealmId getLobbyRealm() {
        var settings = getData().getInfo().getSettings();
        return RealmId.of(settings.get("lobby-realm").getAsString());
    }

}
