package dev.matswuuu.scp.lifecycle;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.game.LoadingState;
import dev.matswuuu.scp.map.GameSCPMapService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.multiarena.event.ArenaTerminateEvent;
import ru.cristalix.core.multiarena.event.PlayerJoinArenaEvent;
import ru.cristalix.core.multiarena.event.PlayerLeaveArenaEvent;

import java.util.Set;

public class LifecycleManager {

    private final IArenaController<IArena> arenaController;
    private final GameService gameService;
    private final GameSCPMapService mapService;
    private final Set<GameLifecycle> gameLifecycles;

    public LifecycleManager(IArenaController<IArena> arenaController,
                            GameService gameService,
                            GameSCPMapService mapService,
                            Set<GameLifecycle> gameLifecycles) {
        this.arenaController = arenaController;
        this.gameService = gameService;
        this.mapService = mapService;
        this.gameLifecycles = gameLifecycles;
    }

    public void start(GameSCPArena arena) {
        var gameMap = arena.getGameMap();
        gameService.setLoadingState(arena, LoadingState.LOADING_MAP);
    }

    public void onMapLoaded(GameSCPArena arena) {
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.preinitialize(arena);
        }
        gameService.setLoadingState(arena, null);
    }

    @EventHandler
    public void onArenaTerminated(ArenaTerminateEvent event) {
        var arena = (GameSCPArena) event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.stop(arena);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinArenaEvent event) {
        var player = event.getPlayer().getBungeePlayer();
        if (!(player instanceof SCPSessionPlayer scpPlayer)) return;

        var arena = event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            if (gameLifecycle instanceof PlayerGameLifecycle playerGameLifecycle) {
                playerGameLifecycle.onPlayerJoin(scpPlayer, (GameSCPArena) arena);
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
