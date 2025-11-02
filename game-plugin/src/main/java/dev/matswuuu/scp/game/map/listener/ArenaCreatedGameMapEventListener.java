package dev.matswuuu.scp.game.map.listener;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.map.GameMapService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.ArenaCreatedEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArenaCreatedGameMapEventListener
        implements BukkitEventListener<ArenaCreatedEvent> {

    GameMapService mapService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.HIGHEST;
    }

    @Override
    public void onEvent(ArenaCreatedEvent event) {
        var arena = (SCPArena) event.getArena();
        var mapConfig = arena.getGameMap();
        var location = new Location(arena.getGameWorld().getWorld(), 0, 100, 0);

        mapService.loadMap(arena, mapConfig, location).exceptionally(e -> {
            log.error("Failed to load map {}", mapConfig, e);
            arena.close();
            return null;
        }).join();
    }

}
