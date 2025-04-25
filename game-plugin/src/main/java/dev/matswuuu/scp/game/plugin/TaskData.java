package dev.matswuuu.scp.game.plugin;

import org.springframework.scheduling.config.FixedRateTask;
import org.springframework.scheduling.config.OneTimeTask;
import org.springframework.scheduling.config.Task;
import org.springframework.util.Assert;

import java.time.Duration;

public record TaskData(Runnable runnable,
                       Duration interval,
                       Duration initialDelay) {

    public Task getTask() {
        Task task = null;
        if (!interval.isNegative()) {
            task = new FixedRateTask(runnable, interval, initialDelay);
        }

        if (task == null) {
            Assert.state(initialDelay.isPositive(), "One-time task only supported with specified initial delay");
            task = new OneTimeTask(runnable, initialDelay);
        }

        return task;
    }

}
