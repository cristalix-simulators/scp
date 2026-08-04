package dev.matswuuu.sprukkit.configuration.cache;

import com.github.benmanes.caffeine.cache.Expiry;
import org.jetbrains.annotations.NotNull;

public class ScheduledExpiry implements Expiry<Object, Object> {

    @Override
    public long expireAfterCreate(@NotNull Object key,
                                  @NotNull Object value,
                                  long currentTime) {
        if (value instanceof Cooldown cooldown) {
            return cooldown.expire;
        }

        return Long.MAX_VALUE;
    }

    @Override
    public long expireAfterUpdate(@NotNull Object key,
                                  @NotNull Object value,
                                  long currentTime,
                                  long currentDuration) {
        return currentDuration;
    }

    @Override
    public long expireAfterRead(@NotNull Object key,
                                @NotNull Object value,
                                long currentTime,
                                long currentDuration) {
        return currentDuration;
    }

    public record Cooldown(long expire) {

    }

}