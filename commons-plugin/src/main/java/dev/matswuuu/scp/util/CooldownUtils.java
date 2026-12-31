package dev.matswuuu.scp.util;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@UtilityClass
public class CooldownUtils {

    private final Cache<String, Long> cooldowns = CacheBuilder.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    public void setCooldown(String uniqueId, String id, long time, TimeUnit timeUnit) {
        cooldowns.put(uniqueId + ":" + id, System.currentTimeMillis() + timeUnit.toMillis(time));
    }

    public long getCooldown(String uniqueId, String id) {
        var next = cooldowns.getIfPresent(uniqueId + ":" + id);
        return next == null ? 0 : next;
    }

    public boolean hasCooldown(String uniqueId, String id) {
        return getCooldown(uniqueId, id) > System.currentTimeMillis();
    }

    public boolean execute(String uniqueId, String id,
                           Runnable runnable, long time, TimeUnit timeUnit) {
        if (hasCooldown(uniqueId, id)) return false;

        runnable.run();
        setCooldown(uniqueId, id, time, timeUnit);
        return true;
    }

    public boolean execute(Player player, String id,
                           Runnable runnable, long time, TimeUnit timeUnit) {
        return execute(player.getName(), id, runnable, time, timeUnit);
    }

}
