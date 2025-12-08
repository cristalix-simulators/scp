package dev.matswuuu.scp.game.arena;

import dev.matswuuu.scp.game.game.LoadingState;
import dev.matswuuu.scp.plugin.arena.SCPArena;
import dev.matswuuu.scp.plugin.chat.ChatType;
import dev.matswuuu.scp.plugin.map.structure.GameMap;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.role.reborn.WaveRebornData;
import dev.matswuuu.sprukkit.game.world.data.GameWorld;
import dev.matswuuu.sprukkit.multiarena.arena.ArenaPlayer;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import gg.cristalix.wada.component.multichat.data.ChatData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.multiarena.ArenaData;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GameSCPArena extends SprukkitArena implements SCPArena {

    public static final String DEFAULT_WORLD = "default_world";

    final WaveRebornData rebornData = new WaveRebornData();
    final Map<ChatType, ChatData> chats = new EnumMap<>(ChatType.class);
    final GameMap gameMap;

    long timerStart;
    LoadingState loadingState;

    int waveCount;

    boolean activatedWarhead;
    long warheadDetonation;

    boolean ended;

    public GameSCPArena(ArenaData data, Plugin plugin, GameMap gameMap) {
        super(data, plugin);
        this.gameMap = gameMap;
    }

    @Override
    public ArenaPlayer createPlayer(UUID playerId) {
        return new SCPSessionPlayer(playerId);
    }

    @Override
    public Location getSpawnLocation() {
        var defaultWorld = Bukkit.getWorld(DEFAULT_WORLD);
        return new Location(defaultWorld, 0, 256, 0);
    }

    @Override
    public UUID getId() {
        return data.getId();
    }

}
