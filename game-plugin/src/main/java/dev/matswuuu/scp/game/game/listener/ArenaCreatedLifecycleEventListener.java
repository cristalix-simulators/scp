package dev.matswuuu.scp.game.game.listener;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.game.event.GameStartEvent;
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
public class ArenaCreatedLifecycleEventListener
        implements BukkitEventListener<ArenaCreatedEvent> {

    Set<GameLifecycle> gameLifecycles;

    @Override
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public void onEvent(ArenaCreatedEvent event) {
        var arena = (SCPArena) event.getArena();
        for (var gameLifecycle : gameLifecycles) {
            gameLifecycle.preinitialize(arena);
        }
    }

}
