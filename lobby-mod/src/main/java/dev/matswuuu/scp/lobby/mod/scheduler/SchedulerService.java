package dev.matswuuu.scp.lobby.mod.scheduler;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.service.logger.LoggingService;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.Collection;
import java.util.HashSet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SchedulerService implements Manager {

    Collection<Loop> loops = new HashSet<>();
    // Используем свой шедулер, т.к. вариант с ивентом/шедулером из клиентапи
    // напрямую зависит от фпс
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    @Override
    public void initialize() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                val current = System.currentTimeMillis();
                for (val loop : loops) {
                    if (current - loop.last >= loop.every) {
                        loop.runnable.run();
                        loop.last = current;
                    }
                }
            } catch (Exception e) {
                LoggingService.error("Error while executing async task {}", e);
            }
        }, 0, 1, TimeUnit.MILLISECONDS);
    }

    @Override
    public void disable() {
        scheduler.shutdownNow();
    }

    public Loop registerRunnable(long time, TimeUnit timeUnit, Runnable runnable) {
        val every = timeUnit.toMillis(time);
        val loop = new Loop(runnable, every);
        loops.add(loop);
        return loop;
    }

    public Loop registerRunnable(long milliseconds, Runnable runnable) {
        return registerRunnable(milliseconds, TimeUnit.MILLISECONDS, runnable);
    }

    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Data
    public static class Loop {

        Runnable runnable;
        long every;

        @NonFinal
        long last;

    }

}
