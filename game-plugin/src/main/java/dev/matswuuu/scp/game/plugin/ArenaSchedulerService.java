package dev.matswuuu.scp.game.plugin;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_12_R1.scheduler.CraftTask;
import org.bukkit.scheduler.BukkitTask;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;
import org.springframework.scheduling.config.OneTimeTask;
import org.springframework.scheduling.config.Task;
import org.springframework.stereotype.Service;
import ru.cristalix.core.event.EventContext;
import ru.cristalix.core.multiarena.Arena;
import ru.cristalix.core.multiarena.IArena;

import java.util.Collection;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

//@ConditionalonGameMode
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArenaSchedulerService {

    Table<String, String, Collection<Task>> taskTable = HashBasedTable.create();
    SchedulerService schedulerService;

    public Collection<BukkitTask> runTasks(IArena arena) {
        var info = arena.getData().getInfo();
        var type = info.getType();
        var name = info.getName();
        var tasks = taskTable.get(type, name);
        if (tasks == null) return null;

        schedulerService.scheduleSyncDelayedTask()

        // todo: store tasks in arena instance

        OneTime Task
        ScheduledAnnotationBeanPostProcessor
        for (CraftTask task : tasks) {
            task.de
        }
        new CraftTask().cancel();

        schedulerService.runtas()
    }

}
 