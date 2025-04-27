package dev.matswuuu.scp.lobby.plugin.listener.cancellable;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityDamageEvent;
import org.springframework.stereotype.Component;

@Component
public class CancellableEntityDamageEventListener<T extends EntityDamageEvent & Cancellable>
        implements BukkitEventListener<T> {

    @Override
    public void onEvent(T event) {
        var cancelled = event.getCause() != EntityDamageEvent.DamageCause.CUSTOM;
        if (cancelled) {  // Set only if cancelled
            event.setCancelled(true);
        }
    }

}
