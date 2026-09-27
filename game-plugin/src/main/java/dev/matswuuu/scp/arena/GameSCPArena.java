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
import org.jetbrains.annotations.Nullable;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.multiarena.Arena;
import ru.cristalix.core.multiarena.ArenaData;
import ru.cristalix.core.multiarena.ArenaStatus;
import ru.cristalix.core.realm.RealmId;

import java.util.*;
import java.util.stream.Collectors;

@Setter
@Getter
public class GameSCPArena extends Arena implements SCPArena {

    public static final String DEFAULT_WORLD = "default_world";

    private final Multimap<String, BaseWorld> maps = HashMultimap.create();
    private final Map<UUID, SCPSessionPlayer> scpPlayers = new HashMap<>();
    private final Set<SCPSessionPlayer> npcPlayers = new HashSet<>();
    private final WaveRebornData rebornData = new WaveRebornData();
    private final Map<ChatType, ChatData> chats = new EnumMap<>(ChatType.class);
    private final GameMap gameMap;
    private final long initializationTime = System.currentTimeMillis();

    private long timerStart;
    private LoadingState loadingState;

    private int waveCount;

    private boolean activatedWarhead;
    private long warheadDetonation;
    private boolean warheadDetonated;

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

    /**
     * @return the arena's map world, or {@code null} until the map world has been loaded. A map load
     *         can legitimately end without one (the map folder on disk is not a usable world), so
     *         this is a real state and callers MUST handle {@code null}.
     */
    @Override
    @Nullable
    public BaseWorld getMap() {
        // HashMultimap holds no null, so the old unconditional next() threw NoSuchElementException on
        // an arena whose map was refused, which aborted the remaining teardown steps of the arena
        // that was stopping. The existing null checks in ElevatorService and TimerService are only
        // correct because of this.
        return maps.isEmpty() ? null : maps.values().iterator().next();
    }

    @Override
    public void initialize() {
        setStatus(ArenaStatus.WAITING_PLAYERS);
    }

    public Object addPlayer(Player player) {
        UUID playerId = player.getUniqueId();
        // TODO: Check for spectator player, return SpectatorPlayer

        SCPSessionPlayer scpPlayer = scpPlayers.computeIfAbsent(playerId, SCPSessionPlayer::new);
        player.setBungeePlayer(scpPlayer);
        return scpPlayer;
    }

    public Set<SCPSessionPlayer> getSCPPlayers() {
        return getPlayers().stream()
                .map(Player::getBungeePlayer)
                .filter(SCPSessionPlayer.class::isInstance)
                .map(SCPSessionPlayer.class::cast)
                .collect(Collectors.toSet());
    }

    public Set<SCPSessionPlayer> getPlayers(String zone) {
        return getSCPPlayers().stream()
                .filter(player -> player.getCurrentStructure() != null)
                .filter(player -> player.getCurrentStructure().getScheme().getZone().equals(zone))
                .collect(Collectors.toSet());
    }

    public void addNpcPlayer(SCPSessionPlayer scpPlayer) {
        npcPlayers.add(scpPlayer);
    }

    public void removeNpcPlayer(SCPSessionPlayer scpPlayer) {
        npcPlayers.remove(scpPlayer);
    }

    public Set<SCPSessionPlayer> getNpcPlayers() {
        return Collections.unmodifiableSet(npcPlayers);
    }

    public Map<UUID, JsonObject> getPlayerMetadata() {
        JsonObject settings = getData().getInfo().getSettings();
        JsonObject playerMetadata = settings.getAsJsonObject("playerMetadata");
        return playerMetadata.asMap().entrySet().stream()
                .collect(Collectors.toMap(e -> UUID.fromString(e.getKey()), e -> e.getValue().getAsJsonObject()));
    }

    public void reset() {
        scpPlayers.clear();
        npcPlayers.clear();
        rebornData.reset();
        chats.clear();
        waveCount = 0;
        activatedWarhead = false;
        warheadDetonation = 0;
        warheadDetonated = false;
        ended = false;
    }

    public RealmId getLobbyRealm() {
        JsonObject settings = getData().getInfo().getSettings();
        return RealmId.of(settings.get("lobby-realm").getAsString());
    }

    public boolean isWarheadDetonated() {
        return warheadDetonated;
    }

}
