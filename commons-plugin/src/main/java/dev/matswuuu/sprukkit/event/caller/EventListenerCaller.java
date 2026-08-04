package dev.matswuuu.sprukkit.event.caller;

import dev.matswuuu.sprukkit.event.BukkitEvent;
import dev.matswuuu.sprukkit.event.listener.EventListener;
import org.bukkit.event.Event;

/**
 * Class for calling event listener.
 * Is useful for proxied listeners
 * @param <L>
 */
public interface EventListenerCaller<
        E extends Event,
        T extends BukkitEvent<E>,
        L extends EventListener<E, T>> {

    Class<?> getListenerClass();

    void call(L listener, T event);

}
