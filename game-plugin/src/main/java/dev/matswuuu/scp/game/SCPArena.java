package dev.matswuuu.scp.game;

import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.sprukkit.multiarena.arena.ArenaPlayer;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.multiarena.ArenaData;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCPArena extends SprukkitArena {

    long timerStart;

    public SCPArena(ArenaData data) {
        super(data);
    }

    @Override
    public ArenaPlayer createPlayer(UUID playerId) {
        return new SCPSessionPlayer(playerId);
    }


}
