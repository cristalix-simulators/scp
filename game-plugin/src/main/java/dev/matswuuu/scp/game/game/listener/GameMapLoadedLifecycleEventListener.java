package dev.matswuuu.scp.game.game.listener;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.scp.game.map.event.GameMapLoadedEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.ArenaCreatedEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameMapLoadedLifecycleEventListener
        implements BukkitEventListener<GameMapLoadedEvent> {

    GameService gameService;
    Set<GameLifecycle> gameLifecycles;

    @Override
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public void onEvent(GameMapLoadedEvent event) {
        var arena = (GameSCPArena) event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.preinitialize(arena);
        }

        gameService.setLoadingState(arena, null);
    }

}
