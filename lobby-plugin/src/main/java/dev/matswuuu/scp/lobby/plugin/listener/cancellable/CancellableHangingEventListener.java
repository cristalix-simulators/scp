package dev.matswuuu.scp.lobby.plugin.listener.cancellable;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.annotation.condition.ConditionalOnArenaMode;
import org.bukkit.event.Cancellable;
import org.bukkit.event.hanging.HangingEvent;
import org.springframework.stereotype.Component;

@ConditionalOnArenaMode
@Component
public class CancellableHangingEventListener<T extends HangingEvent & Cancellable>
        implements BukkitEventListener<T> {

    @Override
    public void onEvent(T event) {
        event.setCancelled(true);
    }

}
