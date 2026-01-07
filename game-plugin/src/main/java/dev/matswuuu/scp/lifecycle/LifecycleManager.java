package dev.matswuuu.scp.lifecycle;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.game.event.GameEndEvent;
import dev.matswuuu.scp.game.event.GameStartEvent;
import dev.matswuuu.scp.map.event.GameMapLoadedEvent;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerQuitArenaEvent;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class LifecycleManager {

    private final Set<GameLifecycle> gameLifecycles;
    private final GameService gameService;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onMapLoaded(GameMapLoadedEvent event) {
        var arena = (GameSCPArena) event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.preinitialize(arena);
        }

        gameService.setLoadingState(arena, null);
    }

    @GenericEventHandler
    public void onGameStart(GameStartEvent event) {
        var arena = event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.initialize(arena);
        }
    }

    @GenericEventHandler
    public void onGameEnd(GameEndEvent event) {
        var arena = event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.stop(arena);
        }
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinArenaEvent event) {
        var player = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getPlayer());
        var arena = event.getArena();

        for (var gameLifecycle : gameLifecycles) {
            if (gameLifecycle instanceof PlayerGameLifecycle playerGameLifecycle) {
                playerGameLifecycle.onPlayerJoin(player, (GameSCPArena) arena);
            }
        }
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitArenaEvent<GameSCPArena> event) {
        var player = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getPlayer());
        var arena = event.getArena();

        for (var gameLifecycle : gameLifecycles) {
            if (gameLifecycle instanceof PlayerGameLifecycle playerGameLifecycle) {
                playerGameLifecycle.onPlayerQuit(player, arena);
            }
        }
    }

}
