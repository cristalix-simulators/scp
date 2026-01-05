package dev.matswuuu.scp.game.arena.timer;

import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.arena.timer.configuration.TimerProperties;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.multiarena.ArenaStatus;

import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TimerService {

    SprukkitArenaController<SprukkitArena> arenaController;
    GameService gameService;
    TimerProperties timerProperties;

    @BukkitScheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void updateArenaStatus() {
        for (var a : arenaController.getActiveArenas()) {
            var arena = (GameSCPArena) a;
            if (arena.getStatus() != ArenaStatus.WAITING_PLAYERS) continue;

            updateTimer(arena);
            updateArenaStatus(arena);
        }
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

        var waitingTime = timerProperties.getWaitingTime().toMillis();
        var speedMultiplier = timerProperties.getSpeedMultiplier();
        return (long) Math.min(waitingTime,
                waitingTime * (max - waiting) * speedMultiplier);
    }

    public void updateTimer(GameSCPArena arena) {
        var players = arena.getPlayers();
        var arenaInfo = arena.getData().getInfo();

        // If map is not yet loaded
        if (arena.getGameWorld() == null) return;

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

        ModTransferManager.get().send(SCPChannel.TIMER_UPDATE, players,
            waiting,
            required,
            timerStart,
            timerEnd
        );
    }

}
