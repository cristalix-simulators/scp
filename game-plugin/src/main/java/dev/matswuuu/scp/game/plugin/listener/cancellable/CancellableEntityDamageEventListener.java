package dev.matswuuu.scp.game.plugin.listener.cancellable;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityDamageEvent;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
public class CancellableEntityDamageEventListener<T extends EntityDamageEvent & Cancellable>
        implements BukkitEventListener<T> {

    private static final Set<EntityDamageEvent.DamageCause> ENABLED_CAUSES = EnumSet.of(
            EntityDamageEvent.DamageCause.CUSTOM,
            EntityDamageEvent.DamageCause.FALL
    );

    @Override
    public void onEvent(T event) {
        var cause = event.getCause();
        var cancelled = !ENABLED_CAUSES.contains(cause);
        if (cancelled) {  // Set only if cancelled
            event.setCancelled(true);
        }

        if (cause == EntityDamageEvent.DamageCause.FALL) {
            event.setDamage(event.getDamage() * 2);
        }
    }

}
