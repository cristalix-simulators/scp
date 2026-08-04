package dev.matswuuu.sprukkit.scheduling;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandle;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BukkitScheduledRegistrar {

    AbstractSpringPlugin plugin;

    private void callMethod(Object instance, MethodHandle methodHandle) {
        try {
            methodHandle.invoke(instance);
        } catch (Throwable e) {
            log.error("Unexpected error occurred while invoking scheduled method", e);
        }
    }

    public void register(Object instance, MethodHandle methodHandle, BukkitScheduled scheduled) {
        var timeUnit = scheduled.timeUnit();
        var delay = timeUnit.toMillis(scheduled.fixedDelay()) / 50;
        var period = timeUnit.toMillis(scheduled.fixedRate()) / 50;
        var async = scheduled.async();

        if (async) {
            Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () ->
                    callMethod(instance, methodHandle), delay, period);
        } else {
            Bukkit.getScheduler().runTaskTimer(plugin, () ->
                    callMethod(instance, methodHandle), delay, period);
        }
    }

}
