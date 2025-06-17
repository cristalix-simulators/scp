package dev.matswuuu.scp.game.player;

import dev.matswuuu.scp.game.SCPArena;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameSessionPlayerService implements SessionPlayerService {

    SprukkitArenaController<SprukkitArena> arenaController;

    @Override
    public SCPPlayer getSessionPlayer(UUID playerId) {
        var arena = arenaController.getArenaByPlayer(playerId);
        return arena.getArenaPlayer(playerId);
    }

}
