package dev.matswuuu.sprukkit.event.listener;

import dev.matswuuu.sprukkit.event.BukkitEvent;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;

import java.util.Set;

public interface EventListener<E extends Event, T extends BukkitEvent<E>>  {

    default EventPriority getPriority() {
        return EventPriority.NORMAL;
    }

    default boolean isIgnoringCancelled() {
        return false;
    }

    /**
     * @return Классы, которые не будут зарегистрированы
     */
    default Set<String> getIgnoredEvents() {
        return Set.of();
    }

    // Is used for checking ClassCastException
    // Must not be overridden
    default void _onEvent(T event) {
    }

}