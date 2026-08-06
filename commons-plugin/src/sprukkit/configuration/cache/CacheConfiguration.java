package dev.matswuuu.sprukkit.configuration.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import dev.matswuuu.sprukkit.event.cache.CacheRemovedEvent;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executor;

@EnableCaching
@Configuration
public class CacheConfiguration {

    @Bean
    public Caffeine<Object, Object> caffeine(Executor taskExecutor) {
        return Caffeine.newBuilder()
                .executor(taskExecutor)
                .expireAfter(new ScheduledExpiry())
                .removalListener((key, value, cause) -> {
                    if (value instanceof ScheduledExpiry.Cooldown) {
                        new CacheRemovedEvent((String) key, cause).callEvent();
                    }
                });
    }

    @Bean
    public CacheManager cacheManager(Caffeine<Object, Object> caffeine) {
        var cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(caffeine);
        return cacheManager;
    }

}
