package dev.matswuuu.scp.game.arena.timer.listener;

import dev.matswuuu.scp.game.SCPArena;
import dev.matswuuu.scp.game.arena.timer.TimerService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerQuitArenaEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitArenaTimerEventListener
        implements BukkitEventListener<PlayerQuitArenaEvent<SCPArena>> {

    TimerService timerService;

    @Override
    public void onEvent(PlayerQuitArenaEvent<SCPArena> event) {
        var arena = event.getArena();
        timerService.updateTimer(arena);
    }

}
