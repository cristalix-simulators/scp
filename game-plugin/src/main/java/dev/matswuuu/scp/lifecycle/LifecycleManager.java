package dev.matswuuu.scp.lifecycle;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.game.LoadingState;
import dev.matswuuu.scp.map.GameSCPMapService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.multiarena.event.ArenaTerminateEvent;
import ru.cristalix.core.multiarena.event.PlayerJoinArenaEvent;
import ru.cristalix.core.multiarena.event.PlayerLeaveArenaEvent;

import java.util.LinkedHashSet;
import java.util.Set;

public class LifecycleManager implements Listener {

    private final Set<GameLifecycle> gameLifecycles = new LinkedHashSet<>();
    private final GameService gameService;

    public LifecycleManager(GameService gameService) {
        this.gameService = gameService;
    }

    public void registerLifecycle(GameLifecycle lifecycle) {
        this.gameLifecycles.add(lifecycle);
    }

    public void onMapLoaded(GameSCPArena arena) {
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.preinitialize(arena);
        }
        gameService.setLoadingState(arena, null);
    }

    public void onGameStart(GameSCPArena arena) {
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.initialize(arena);
        }
    }

    @EventHandler
    public void onArenaTerminated(ArenaTerminateEvent event) {
        var arena = (GameSCPArena) event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.stop(arena);
        }
        arena.reset();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinArenaEvent event) {
        var player = event.getPlayer().getBungeePlayer();
        if (!(player instanceof SCPSessionPlayer scpPlayer)) return;

        var arena = (GameSCPArena) event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            if (gameLifecycle instanceof PlayerGameLifecycle playerGameLifecycle) {
                playerGameLifecycle.onPlayerJoin(scpPlayer, arena);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerLeaveArenaEvent event) {
        var player = event.getPlayer().getBungeePlayer();
        if (!(player instanceof SCPSessionPlayer scpPlayer)) return;

        var arena = (GameSCPArena) event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            if (gameLifecycle instanceof PlayerGameLifecycle playerGameLifecycle) {
                playerGameLifecycle.onPlayerQuit(scpPlayer, arena);
            }
        }
    }

}
