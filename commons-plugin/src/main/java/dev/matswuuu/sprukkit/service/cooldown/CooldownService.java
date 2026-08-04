package dev.matswuuu.sprukkit.service.cooldown;

import dev.matswuuu.sprukkit.data.cooldown.Cooldownable;
import dev.matswuuu.sprukkit.event.cache.CacheRemovedEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CooldownService {

    CacheManager cacheManager;

    private String getKey(String uniqueId, String id) {
        return uniqueId + CacheRemovedEvent.DELIMITER + id;
    }

    public void setCachedCooldown(String uniqueId, String id,
                                  long time, TimeUnit timeUnit) {
        var next = System.currentTimeMillis() + timeUnit.toMillis(time);
        if (next == 0) return;

        var cache = cacheManager.getCache(uniqueId);
        assert cache != null;

        var key = getKey(uniqueId, id);
        cache.put(key, next);
    }

    public void setCachedCooldown(Cooldownable cooldownable, String id,
                                  long time, TimeUnit timeUnit) {
        setCachedCooldown(cooldownable.getUniqueId(), id, time, timeUnit);
    }

    public void setCooldown(Cooldownable cooldownable, String id,
                            long time, TimeUnit timeUnit) {
        setCachedCooldown(cooldownable, id, time, timeUnit);
        var next = System.currentTimeMillis() + timeUnit.toMillis(time);
        if (next != 0) {
            cooldownable.getCooldownMap().put(id, next);
        }
    }

    public long getCooldown(String uniqueId, String id) {
        Long next = null;
        var cache = cacheManager.getCache(uniqueId);
        if (cache != null) {
            var key = getKey(uniqueId, id);
            next = cache.get(key, Long.class);
        }

        return next == null ? 0 : next;
    }

    public long getCooldown(Cooldownable cooldownable, String id) {
        var next = cooldownable.getCooldownMap().get(id);
        return next != null ? next : getCooldown(cooldownable.getUniqueId(), id);
    }

    public boolean hasCooldown(String uniqueId, String id) {
        return getCooldown(uniqueId, id) > System.currentTimeMillis();
    }

    public boolean hasCooldown(Cooldownable cooldownable, String id) {
        return getCooldown(cooldownable, id) > System.currentTimeMillis();
    }

    public boolean cacheExecute(String uniqueId, String id,
                                Runnable runnable, long time, TimeUnit timeUnit) {
        if (hasCooldown(uniqueId, id)) return false;

        runnable.run();
        setCachedCooldown(uniqueId, id, time, timeUnit);
        return true;
    }

    public boolean cacheExecute(Cooldownable cooldownable, String id,
                                Runnable runnable, long time, TimeUnit timeUnit) {
        return cacheExecute(cooldownable.getUniqueId(), id, runnable, time, timeUnit);
    }

    public boolean execute(Cooldownable cooldownable, String id,
                           Runnable runnable, long time, TimeUnit timeUnit) {
        if (hasCooldown(cooldownable, id)) return false;

        runnable.run();
        setCooldown(cooldownable, id, time, timeUnit);
        return true;
    }

}
