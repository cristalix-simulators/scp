package dev.matswuuu.sprukkit.event.caller;

import dev.matswuuu.sprukkit.event.BukkitEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.bukkit.event.Event;
import org.springframework.stereotype.Component;

@Component
public class BukkitEventListenerCaller implements EventListenerCaller<Event, BukkitEvent<Event>, BukkitEventListener<Event>> {

    @Override
    public Class<?> getListenerClass() {
        return BukkitEventListener.class;
    }

    @Override
    public void call(BukkitEventListener<Event> listener, BukkitEvent<Event> event) {
        var bukkitEvent = event.getBukkitEvent();
        listener.onEvent(bukkitEvent);
    }

}
