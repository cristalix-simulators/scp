package dev.matswuuu.sprukkit.scheduler;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.jetbrains.annotations.NotNull;
import org.spigotmc.AsyncCatcher;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UnsafeTaskScheduler implements ScheduledExecutorService {

    SchedulerService schedulerService;

    private Runnable toRunnable(Callable<?> callable) {
        return runnable(() -> {
            try {
                callable.call();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }}
        );
    }

    private Runnable runnable(Runnable runnable) {
        return () -> {
            AsyncCatcher.enabled = false;
            runnable.run();
            AsyncCatcher.enabled = true;
        };
    }

    private <V> Callable<V> callable(Callable<V> callable) {
        return () -> {
            AsyncCatcher.enabled = false;
            var r = callable.call();
            AsyncCatcher.enabled = true;
            return r;
        };
    }


    @NotNull
    @Override
    public ScheduledFuture<?> schedule(@NotNull Runnable command,
                                       long delay,
                                       @NotNull TimeUnit unit) {
        return schedulerService.schedule(runnable(command), delay, unit);
    }

    @NotNull
    @Override
    public <V> ScheduledFuture<V> schedule(@NotNull Callable<V> callable,
                                           long delay,
                                           @NotNull TimeUnit unit) {
        return schedulerService.schedule(callable(callable), delay, unit);
    }

    @NotNull
    @Override
    public ScheduledFuture<?> scheduleAtFixedRate(@NotNull Runnable command,
                                                  long initialDelay,
                                                  long period,
                                                  @NotNull TimeUnit unit) {
        return schedulerService.scheduleAtFixedRate(runnable(command), initialDelay, period, unit);
    }

    @NotNull
    @Override
    public ScheduledFuture<?> scheduleWithFixedDelay(@NotNull Runnable command,
                                                     long initialDelay,
                                                     long delay,
                                                     @NotNull TimeUnit unit) {
        return scheduleAtFixedRate(runnable(command), initialDelay, delay, unit);
    }

    @Override
    public void shutdown() {
    }

    @NotNull
    @Override
    public List<Runnable> shutdownNow() {
        return List.of();
    }

    @Override
    public boolean isShutdown() {
        return MinecraftServer.SERVER.isRestarting;
    }

    @Override
    public boolean isTerminated() {
        return MinecraftServer.SERVER.isRestarting;
    }

    @Override
    public boolean awaitTermination(long timeout, @NotNull TimeUnit unit) {
        return true;
    }

    @NotNull
    @Override
    public <T> Future<T> submit(@NotNull Callable<T> task) {
        toRunnable(task).run();
        return CompletableFuture.completedFuture(null);
    }

    @NotNull
    @Override
    public <T> Future<T> submit(@NotNull Runnable task, T result) {
        runnable(task).run();
        return CompletableFuture.completedFuture(result);
    }

    @NotNull
    @Override
    public Future<?> submit(@NotNull Runnable task) {
        runnable(task).run();
        return CompletableFuture.completedFuture(null);
    }

    @NotNull
    @Override
    public <T> List<Future<T>> invokeAll(@NotNull Collection<? extends Callable<T>> tasks) {
        return tasks.stream()
                .map(this::submit)
                .toList();
    }

    @NotNull
    @Override
    public <T> List<Future<T>> invokeAll(@NotNull Collection<? extends Callable<T>> tasks,
                                         long timeout,
                                         @NotNull TimeUnit unit) {
        return tasks.stream()
                .map(this::submit)
                .toList();
    }

    @SneakyThrows
    @NotNull
    @Override
    public <T> T invokeAny(@NotNull Collection<? extends Callable<T>> tasks) {
        return tasks.iterator().next().call();
    }


    @Override
    public <T> T invokeAny(@NotNull Collection<? extends Callable<T>> tasks,
                           long timeout,
                           @NotNull TimeUnit unit) {
        return null;
    }

    @Override
    public void execute(@NotNull Runnable command) {
        runnable(command).run();
    }

}
