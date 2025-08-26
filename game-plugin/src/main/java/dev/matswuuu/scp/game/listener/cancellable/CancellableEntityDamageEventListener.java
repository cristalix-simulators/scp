package dev.matswuuu.scp.game.listener.cancellable;

import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
public class CancellableEntityDamageEventListener<T extends EntityDamageEvent & Cancellable>
        implements BukkitEventListener<T> {

    private static final double FALL_DAMAGE_MULTIPLIER = 1.5;
    private static final Set<EntityDamageEvent.DamageCause> ENABLED_CAUSES = EnumSet.of(
            EntityDamageEvent.DamageCause.CUSTOM,
            EntityDamageEvent.DamageCause.VOID,
            EntityDamageEvent.DamageCause.SUFFOCATION,

            EntityDamageEvent.DamageCause.FALL,
            EntityDamageEvent.DamageCause.ENTITY_ATTACK
    );

    @Override
    public boolean isIgnoringCancelled() {
        return true;
    }

    @Override
    public void onEvent(T event) {
        var cause = event.getCause();
        var cancelled = !ENABLED_CAUSES.contains(cause);
        if (cancelled) {  // Set only if cancelled
            event.setCancelled(true);
            return;
        }

        var target = event.getEntity();

        switch (cause) {
            case SUFFOCATION -> {
                if (target instanceof Player targetPlayer) {
                    var targetScpPlayer = targetPlayer.<SCPSessionPlayer>getBungeePlayer();
                    if (targetScpPlayer.getRole().getName().equals("scp-106")) {
                        event.setCancelled(true);
                    }
                }
            }
            case FALL -> {
                if (target instanceof Player targetPlayer) {
                    var targetScpPlayer = targetPlayer.<SCPSessionPlayer>getBungeePlayer();
                    if (!DamageService.canDamage(targetScpPlayer, null)) {
                        event.setCancelled(true);
                        return;
                    }
                }

                event.setDamage(event.getDamage() * FALL_DAMAGE_MULTIPLIER);
            }
            case ENTITY_ATTACK -> {
                if (event instanceof EntityDamageByEntityEvent damageByEntityEvent) {
                    var damager = damageByEntityEvent.getDamager();

                    if (target instanceof Player targetPlayer && damager instanceof Player damagerPlayer) {
                        var targetScpPlayer = targetPlayer.<SCPSessionPlayer>getBungeePlayer();
                        var damageScpPlayer = damagerPlayer.<SCPSessionPlayer>getBungeePlayer();

                        if (!DamageService.canDamage(targetScpPlayer, damageScpPlayer)) {
                            event.setCancelled(true);
                        }
                    }
                }
            }
        }
    }

}
