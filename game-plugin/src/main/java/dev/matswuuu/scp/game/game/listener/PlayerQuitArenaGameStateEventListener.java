package dev.matswuuu.scp.game.game.listener;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.scp.game.game.PlayerGameLifecycle;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.event.listener.EventListener;
import dev.matswuuu.sprukkit.multiarena.event.ArenaEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerQuitArenaEvent;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitArenaGameStateEventListener
        implements BukkitEventListener<PlayerQuitArenaEvent<SCPArena>> {

    GameService gameService;

    @Override
    public void onEvent(PlayerQuitArenaEvent<SCPArena> event) {
        var arena = event.getArena();
        gameService.updateState(arena);
    }

}
