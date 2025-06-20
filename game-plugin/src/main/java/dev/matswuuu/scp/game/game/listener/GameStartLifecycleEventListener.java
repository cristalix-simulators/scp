package dev.matswuuu.scp.game.game.listener;

import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.game.event.GameStartEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameStartLifecycleEventListener
        implements BukkitEventListener<GameStartEvent> {

    Set<GameLifecycle> gameLifecycles;

    @Override
    public void onEvent(GameStartEvent event) {
        var arena = event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.initialize(arena);
        }
    }

}
