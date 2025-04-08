package dev.matswuuu.scp.lobby.mod.util;

import lombok.experimental.UtilityClass;
import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@UtilityClass
public class CooldownUtil {

    private final Map<String, Long> cooldownMap = new HashMap<>();

    public void setOnCooldown(String id, long cooldown, TimeUnit timeUnit) {
        cooldownMap.put(id, System.currentTimeMillis() + timeUnit.toMillis(cooldown));
    }

    public void setOnCooldown(String id, long cooldown) {
        setOnCooldown(id, cooldown, TimeUnit.MILLISECONDS);
    }

    public boolean isOnCooldown(String id) {
        return cooldownMap.getOrDefault(id, 0L) > System.currentTimeMillis();
    }

    public void execute(String id, Runnable runnable, long cooldown, TimeUnit timeUnit) {
        if (CooldownUtil.isOnCooldown(id)) return;

        runnable.run();
        setOnCooldown(id, cooldown, timeUnit);
    }

    public void execute(String id, Runnable runnable, long cooldown) {
        execute(id, runnable, cooldown, TimeUnit.MILLISECONDS);
    }

}
