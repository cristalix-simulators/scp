package dev.matswuuu.sprukkit.event.listener;

import dev.matswuuu.sprukkit.event.BukkitEvent;
import org.bukkit.event.Event;

public interface BukkitEventListener<T extends Event> extends EventListener<T, BukkitEvent<T>> {

    void onEvent(T event);

}