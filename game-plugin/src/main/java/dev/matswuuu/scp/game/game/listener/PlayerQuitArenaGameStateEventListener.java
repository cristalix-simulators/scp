package dev.matswuuu.scp.game.game.listener;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerQuitArenaEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitArenaGameStateEventListener
        implements BukkitEventListener<PlayerQuitArenaEvent<GameSCPArena>> {

    GameService gameService;

    @Override
    public void onEvent(PlayerQuitArenaEvent<GameSCPArena> event) {
        var arena = event.getArena();
        gameService.updateState(arena);
    }

}
