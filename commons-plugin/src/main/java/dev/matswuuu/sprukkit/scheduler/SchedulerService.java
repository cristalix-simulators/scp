package dev.matswuuu.sprukkit.scheduler;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scheduler.BukkitWorker;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SchedulerService implements ScheduledExecutorService {

    BukkitScheduler scheduler = Bukkit.getScheduler();
    AbstractSpringPlugin plugin;

    @Autowired
    public void runRepeatingTasks(ApplicationContext context) {
        for (var bean : context.getBeansWithAnnotation(Scheduler.class).values()) {
            var annotation = bean.getClass().getAnnotation(Scheduler.class);
            runTaskTimer((Runnable) bean, annotation.delay(), annotation.period());

            log.debug("Run repeating task {}", bean.getClass().getName());
        }
    }

    public int scheduleSyncDelayedTask(Runnable task, long delay) {
        return scheduler.scheduleSyncDelayedTask(plugin, task, delay);
    }

    public int scheduleSyncDelayedTask(Runnable task) {
        return scheduler.scheduleSyncDelayedTask(plugin, task);
    }

    public int scheduleSyncRepeatingTask(Runnable task, long delay, long period) {
        return scheduler.scheduleSyncRepeatingTask(plugin, task, delay, period);
    }

    public <T> Future<T> callSyncMethod(Callable<T> task) {
        return scheduler.callSyncMethod(plugin, task);
    }

    public void cancelTask(int taskId) {
        scheduler.cancelTask(taskId);
    }

    public void cancelTasks() {
        scheduler.cancelTasks(plugin);
    }

    public void cancelAllTasks() {
        scheduler.cancelAllTasks();
    }

    public boolean isCurrentlyRunning(int taskId) {
        return scheduler.isCurrentlyRunning(taskId);
    }

    public boolean isQueued(int taskId) {
        return scheduler.isQueued(taskId);
    }

    public List<BukkitWorker> getActiveWorkers() {
        return scheduler.getActiveWorkers();
    }

    public List<BukkitTask> getPendingTasks() {
        return scheduler.getPendingTasks();
    }

    public BukkitTask runTask(Runnable runnable) {
        return scheduler.runTask(plugin, runnable);
    }

    public BukkitTask runTaskAsynchronously(Runnable task) {
        return scheduler.runTaskAsynchronously(plugin, task);
    }

    public BukkitTask runTaskLater(Runnable task, long delay) {
        return scheduler.runTaskLater(plugin, task, delay);
    }

    public BukkitTask runTaskLaterAsynchronously(Runnable task, long delay) {
        return scheduler.runTaskLaterAsynchronously(plugin, task, delay);
    }

    public BukkitTask runTaskTimer(Runnable task, long delay, long period) {
        return scheduler.runTaskTimer(plugin, task, delay, period);
    }

    public BukkitTask runTaskTimerAsynchronously(Runnable task, long delay, long period) {
        return scheduler.runTaskTimerAsynchronously(plugin, task, delay, period);
    }

    private long toTicks(long delay, TimeUnit timeUnit) {
        return timeUnit.toMillis(delay) / 1_000 * 20;
    }

    private Runnable toRunnable(Callable<?> callable) {
        return () -> {
            try {
                callable.call();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
    }

    @NotNull
    @Override
    public ScheduledFuture<?> schedule(@NotNull Runnable command,
                                       long delay,
                                       @NotNull TimeUnit unit) {
        var bukkitTask = scheduler.runTaskLater(plugin, command, toTicks(delay, unit));
        return new BukkitScheduledFuture<>(bukkitTask);
    }

    @NotNull
    @Override
    public <V> ScheduledFuture<V> schedule(@NotNull Callable<V> callable,
                                           long delay,
                                           @NotNull TimeUnit unit) {
        var bukkitTask = scheduler.runTaskLater(
                plugin,
                toRunnable(callable),
                toTicks(delay, unit)
        );
        return new BukkitScheduledFuture<>(bukkitTask);
    }

    @NotNull
    @Override
    public ScheduledFuture<?> scheduleAtFixedRate(@NotNull Runnable command,
                                                  long initialDelay,
                                                  long period,
                                                  @NotNull TimeUnit unit) {
        var bukkitTask = scheduler.runTaskTimer(
                plugin,
                command,
                toTicks(initialDelay, unit),
                toTicks(period, unit)
        );
        return new BukkitScheduledFuture<>(bukkitTask);
    }

    @NotNull
    @Override
    public ScheduledFuture<?> scheduleWithFixedDelay(@NotNull Runnable command,
                                                     long initialDelay,
                                                     long delay,
                                                     @NotNull TimeUnit unit) {
        return scheduleAtFixedRate(command, initialDelay, delay, unit);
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
    public boolean awaitTermination(long timeout, @NotNull TimeUnit unit) throws InterruptedException {
        return true;
    }

    @NotNull
    @Override
    public <T> Future<T> submit(@NotNull Callable<T> task) {
        scheduler.runTask(plugin, toRunnable(task));
        return CompletableFuture.completedFuture(null);
    }

    @NotNull
    @Override
    public <T> Future<T> submit(@NotNull Runnable task, T result) {
        scheduler.runTask(plugin, task);
        return CompletableFuture.completedFuture(result);
    }

    @NotNull
    @Override
    public Future<?> submit(@NotNull Runnable task) {
        scheduler.runTask(plugin, task);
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
        scheduler.runTask(plugin, command);
    }

}
