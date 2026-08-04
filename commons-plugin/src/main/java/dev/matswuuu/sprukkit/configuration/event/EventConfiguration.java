package dev.matswuuu.sprukkit.configuration.event;

import com.destroystokyo.paper.event.player.PlayerHandshakeEvent;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerLoginEvent;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Set;

@ConfigurationProperties("sprukkit.event")
@Configuration(proxyBeanMethods = false)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EventConfiguration {

    Collection<String> exclude = Set.of(
            PlayerHandshakeEvent.class.getName(),
            PlayerLoginEvent.class.getName()
    );

    @Lazy
    @Bean
    @Deprecated(forRemoval = true)
    @SuppressWarnings("unchecked")
    public Collection<Class<Event>> eventClasses() {
        return AbstractSpringPlugin.SCAN_RESULT.getSubclasses(Event.class).loadClasses().stream()
                .filter(e -> !Modifier.isAbstract(e.getModifiers()))
                .map(e -> (Class<Event>) e)
                .toList();
    }

}
