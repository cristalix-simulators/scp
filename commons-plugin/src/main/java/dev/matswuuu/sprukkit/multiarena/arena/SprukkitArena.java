package dev.matswuuu.sprukkit.multiarena.arena;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.reflect.TypeToken;
import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.game.world.data.GameWorld;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.multiarena.util.SprukkitTranslate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.event.EventContext;
import ru.cristalix.core.event.filters.WorldEventFilter;
import ru.cristalix.core.multiarena.Arena;
import ru.cristalix.core.multiarena.ArenaData;
import ru.cristalix.core.multiarena.ArenaStatus;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.realm.RealmId;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class SprukkitArena implements IArena {

    private static final long MAX_IDLE_TIME = TimeUnit.SECONDS.toMillis(10);

    Map<UUID, ArenaPlayer> allPlayerMap = new HashMap<>();
    Map<UUID, ArenaPlayer> playerMap = new HashMap<>();
    long initializationTime = System.currentTimeMillis();
    Multimap<String, GameWorld> gameWorldMap = HashMultimap.create();
    List<World> worlds = new ArrayList<>();
    ArenaData data;
    EventContext context;

    @NonFinal
    private boolean closed;

    protected SprukkitArena(ArenaData data, Plugin plugin) {
        this.data = data;
        this.context = new EventContext(plugin, List.of(new WorldEventFilter(worlds)));
    }

    public abstract ArenaPlayer createPlayer(UUID playerId);

    public void kickPlayers(String reason) {
        for (var arenaPlayer : playerMap.values()) {
            var player = arenaPlayer.getPlayer();
            I18n.sendTranslatableMessage(player, reason);
            player.kickPlayer(reason);
        }
    }

    public void unloadWorlds() {
        try {
            for (var gameWorld : gameWorldMap.values()) {
                var world = gameWorld.getWorld();
                if (!Bukkit.unloadWorld(world, false))
                    log.error("Error unloading world {}", gameWorld.getName());

                var file = world.getWorldFolder();
                FileUtils.deleteDirectory(file);
            }
        } catch (IOException exception) {
            log.error("Error deleting world", exception);
        }
    }

    @Override
    public void initialize() {
        setStatus(ArenaStatus.WAITING_PLAYERS);
    }

    @Override
    public void close() {
        if (closed) return;

        var terminationTimestamp = System.currentTimeMillis();

        var id = data.getId().toString();
        log.info("Terminating arena with id {}...", id);

        setStatus(ArenaStatus.TERMINATING);
        kickPlayers(SprukkitTranslate.TERMINATING_ARENA_REASON);
        unloadWorlds();
        closed = true;

        var current = System.currentTimeMillis();
        log.info("Terminated arena with id {} in {} ms.", id, current - terminationTimestamp);
    }

    @Override
    public void setStatus(ArenaStatus status) {
        this.data.setStatus(status);
    }

    @Override
    public ArenaStatus getStatus() {
        return this.data.getStatus();
    }

    @Override
    public void setMetadata(JsonObject jsonObject) {
        this.data.setMetadata(jsonObject);
    }

    @Override
    public JsonObject getMetadata() {
        return this.data.getMetadata();
    }

    @Override
    public boolean isNeedClose() {
        return playerMap.isEmpty() &&
                System.currentTimeMillis() - initializationTime > MAX_IDLE_TIME;
    }

    public Collection<Player> getPlayers() {
        return playerMap.values().stream()
                .map(ArenaPlayer::getPlayer)
                .toList();
    }

    public Collection<UUID> getPlayersIds() {
        return playerMap.keySet();
    }

    @SuppressWarnings("unchecked")
    public <T extends ArenaPlayer> T getArenaPlayer(UUID playerId) {
        return (T) playerMap.get(playerId);
    }

    @SuppressWarnings("unchecked")
    public <T extends ArenaPlayer> Collection<T> getArenaPlayers() {
        return (Collection<T>) playerMap.values();
    }

    @SuppressWarnings("unchecked")
    public <T extends ArenaPlayer> Map<UUID, T> getAllPlayerMap() {
        return (Map<UUID, T>) playerMap;
    }

    public void addArenaPlayer(ArenaPlayer player) {
        var playerId = player.getId();
        allPlayerMap.put(playerId, player);
        playerMap.put(playerId, player);
    }

    public List<World> getWorlds() {
        return gameWorldMap.values().stream()
                .map(GameWorld::getWorld)
                .toList();
    }

    public GameWorld getGameWorld() {
        return gameWorldMap.values().stream()
                .findFirst()
                .orElse(null);
    }

    public Location getSpawnLocation() {
        return gameWorldMap.values().stream()
                .map(GameWorld::getSpawnLocation)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(getWorlds().getFirst().getSpawnLocation());
    }

    @SuppressWarnings("UnstableApiUsage")
    public Map<UUID, Map<String, String>> getPlayerMetadata() {
        var settings = data.getInfo().getSettings();
        return GlobalSerializers.fromJson(settings.get("playerMetadata"),
                new TypeToken<Map<UUID, Map<String, String>>>(){}.getType());
    }

    public RealmId getLobbyRealm() {
        var settings = data.getInfo().getSettings();
        return RealmId.of(settings.get("lobby-realm").getAsString());
    }

}
