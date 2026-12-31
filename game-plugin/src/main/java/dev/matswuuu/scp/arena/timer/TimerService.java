package dev.matswuuu.scp.arena.timer;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.arena.timer.configuration.TimerConfig;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.util.SCPChannel;
import gg.cristalix.wada.transfer.ModTransfer;
import ru.cristalix.core.event.EventContext;
import ru.cristalix.core.multiarena.ArenaStatus;

public class TimerService implements GameLifecycle {

    private final GameService gameService;
    private final ConfigSupplier<TimerConfig> timerConfig;

    public TimerService(GameService gameService,
                        ConfigSupplier<TimerConfig> timerConfig) {
        this.gameService = gameService;
        this.timerConfig = timerConfig;
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.every(20, _ -> {
            if (arena.getStatus() != ArenaStatus.WAITING_PLAYERS) return;
            updateTimer(arena);
            updateArenaStatus(arena);
        });
    }

    private void updateArenaStatus(GameSCPArena arena) {
        var timerStart = arena.getTimerStart();
        if (timerStart == 0) return;

        if (timerStart + getWaitingTime(arena) < System.currentTimeMillis()) {
            gameService.startGame(arena);
        }
    }

    private long getWaitingTime(GameSCPArena arena) {
        var arenaData = arena.getData();
        var arenaInfo = arenaData.getInfo();
        var max = arenaInfo.getMaxPlayers();
        var waiting = arena.getPlayers().size();

        var timerProperties = timerConfig.get();
        var waitingTime = timerProperties.getWaitingTime().toMillis();
        var speedMultiplier = timerProperties.getSpeedMultiplier();
        return (long) Math.min(waitingTime,
                waitingTime * (max - waiting) * speedMultiplier);
    }

    public void updateTimer(GameSCPArena arena) {
        var players = arena.getPlayers();
        var arenaInfo = arena.getData().getInfo();

        // If map is not yet loaded
        if (arena.getMap() == null) return;

        var waiting = players.size();
        var required = arenaInfo.getMinPlayers();
        var timerStart = arena.getTimerStart();
        var timerEnd = 0L;

        if (waiting >= required) {
            if (timerStart == 0) {
                timerStart = System.currentTimeMillis();
                arena.setTimerStart(timerStart);
            }

            timerEnd = timerStart + getWaitingTime(arena);
        } else {
            timerStart = 0;
            arena.setTimerStart(0);
        }

        new ModTransfer()
                .writeInt(waiting)
                .writeInt(required)
                .writeLong(timerStart)
                .writeLong(timerEnd)
                .send(SCPChannel.TIMER_UPDATE, players);
    }

}
