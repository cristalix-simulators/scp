package dev.matswuuu.scp.game;

import dev.matswuuu.scp.game.player.SessionPlayer;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.multiarena.ArenaData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SCPArena extends SprukkitArena {

    Map<UUID, SessionPlayer> playerMap = new HashMap<>();

    public SCPArena(ArenaData data) {
        super(data);
    }

}
