package dev.matswuuu.scp.game.plugin;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.config.FixedRateTask;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArenaScheduledTaskRegistrar {

    Table<String, String, Collection<TaskData>> pendingTasks = HashBasedTable.create();
    TaskScheduler taskScheduler;

    private void scheduleFixedRateTask(FixedRateTask task) {
//        var initialDelay = task.getInitialDelayDuration();
//        if (!initialDelay.isNegative()) {
//            Instant startTime = this.taskScheduler.getClock().instant().plus(task.getInitialDelayDuration());
//            scheduledTask.future =
//                    this.taskScheduler.scheduleWithFixedDelay(task.getRunnable(), startTime, task.getIntervalDuration());
//        }
//        else {
//            scheduledTask.future =
//                    this.taskScheduler.scheduleWithFixedDelay(task.getRunnable(), task.getIntervalDuration());
//        }
    }
//
//    public void addTask(String arenaType, String arenaName, TaskData task) {
//        if (!pendingTasks.contains(arenaType, arenaName)) {
//            pendingTasks.put(arenaType, arenaName, new ArrayList<>());
//        }
//
//        pendingTasks.get(arenaType, arenaName).add(task);
//    }
//
//    public void startTasks(SprukkitArena arena) {
//        var type = arena.getType();
//        var name = arena.getName();
//        var tasks = pendingTasks.get(type, name);
//        for (var taskData : tasks) {
//            var task = taskData.getTask();
//            if (task instanceof FixedRateTask fixedRateTask) {
//                scheduleFixedRateTask(fixedRateTask);
//            }
//
//        }
//    }

}
