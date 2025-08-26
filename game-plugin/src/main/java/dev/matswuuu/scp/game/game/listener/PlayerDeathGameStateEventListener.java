package dev.matswuuu.scp.game.game.listener;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import dev.matswuuu.sprukkit.multiarena.event.ArenaEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.event.EventContext;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDeathGameStateEventListener
        implements ArenaEventListener<PlayerDeathEvent, SCPArena> {

    GameService gameService;

    @Override
    public void onEvent(PlayerDeathEvent event, SCPArena arena) {
        gameService.updateState(arena);
    }

}
