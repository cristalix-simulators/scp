package dev.matswuuu.scp.game.map.listener;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.scp.game.game.LoadingState;
import dev.matswuuu.scp.game.map.GameSCPMapService;
import dev.matswuuu.scp.plugin.map.packet.RequestLoadGameMapPackage;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.ArenaCreatedEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.event.EventPriority;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArenaCreatedGameMapEventListener
        implements BukkitEventListener<ArenaCreatedEvent> {

    GameService gameService;
    GameSCPMapService mapService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.LOWEST;
    }

    @Override
    public void onEvent(ArenaCreatedEvent event) {
        var arena = (GameSCPArena) event.getArena();
        var gameMap = arena.getGameMap();
        gameService.setLoadingState(arena, LoadingState.LOADING_MAP);
        mapService.requestLoadMap(arena, gameMap);
    }

}
