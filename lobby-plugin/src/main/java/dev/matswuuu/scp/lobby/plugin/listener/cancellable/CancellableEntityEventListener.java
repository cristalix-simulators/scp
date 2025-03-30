package dev.matswuuu.scp.lobby.plugin.listener.cancellable;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.annotation.condition.ConditionalOnArenaMode;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.springframework.stereotype.Component;

@ConditionalOnArenaMode
@Component
public class CancellableEntityEventListener<T extends EntityEvent & Cancellable>
        implements BukkitEventListener<T> {

    @Override
    public void onEvent(T event) {
        if (event instanceof EntityDamageEvent event1) {
            event1.setCancelled(event1.getCause() != EntityDamageEvent.DamageCause.CUSTOM);

            if (event instanceof Player player) {
                if (player.getHealth() <= 4) player.setHealth(20);
            }

            if (event instanceof Cow player) {
                if (player.getHealth() <= 4) player.setHealth(20);
            }

            return;
        }

        if (event instanceof EntitySpawnEvent) return;
        if (event instanceof ProjectileLaunchEvent) return;

        event.setCancelled(true);
    }

}
