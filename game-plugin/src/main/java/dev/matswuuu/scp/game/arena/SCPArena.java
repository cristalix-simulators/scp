package dev.matswuuu.scp.game.arena;

import dev.matswuuu.scp.game.map.configuration.structure.GameMap;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.role.reborn.WaveRebornData;
import dev.matswuuu.sprukkit.multiarena.arena.ArenaPlayer;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.multiarena.ArenaData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCPArena extends SprukkitArena {

    final WaveRebornData rebornData = new WaveRebornData();
    final GameMap gameMap;

    long timerStart;

    int waveCount;

    boolean activatedWarhead;
    long warheadDetonation;

    boolean ended;

    public SCPArena(ArenaData data, Plugin plugin, GameMap gameMap) {
        super(data, plugin);
        this.gameMap = gameMap;
    }

    @Override
    public ArenaPlayer createPlayer(UUID playerId) {
        return new SCPSessionPlayer(playerId);
    }

}
