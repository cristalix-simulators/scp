package dev.matswuuu.scp.game.arena.timer.listener;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.arena.timer.TimerService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinArenaTimerEventListener
        implements BukkitEventListener<PlayerJoinArenaEvent<SCPArena>> {

    TimerService timerService;

    @Override
    public void onEvent(PlayerJoinArenaEvent<SCPArena> event) {
        var arena = event.getArena();
        timerService.updateTimer(arena);
    }

}
