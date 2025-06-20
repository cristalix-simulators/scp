package dev.matswuuu.scp.game.game.listener;

import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.game.event.GameEndEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameEndLifecycleEventListener
        implements BukkitEventListener<GameEndEvent> {

    Set<GameLifecycle> gameLifecycles;

    @Override
    public void onEvent(GameEndEvent event) {
        var arena = event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.stop(arena);
        }
    }

}
