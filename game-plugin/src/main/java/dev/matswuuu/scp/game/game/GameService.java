package dev.matswuuu.scp.game.game;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.event.GameEndEvent;
import dev.matswuuu.scp.game.game.event.GameStartEvent;
import dev.matswuuu.scp.game.role.GameRoleService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Service;
import ru.cristalix.core.multiarena.ArenaStatus;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameService {

    GameRoleService roleService;

    public void startGame(SCPArena arena) {
        arena.setStatus(ArenaStatus.STARTED);

        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            roleService.initializePlayerRole(scpPlayer);
        }

        Bukkit.broadcastMessage("резня.");

        new GameStartEvent(arena).callEvent();
    }

    public void endGame(SCPArena arena) {
        new GameEndEvent(arena).callEvent();
    }

}
