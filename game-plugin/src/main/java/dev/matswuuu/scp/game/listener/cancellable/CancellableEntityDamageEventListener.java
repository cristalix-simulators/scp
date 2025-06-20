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
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CancellableEntityDamageEventListener<T extends EntityDamageEvent & Cancellable>
        implements BukkitEventListener<T> {

    private static final double FALL_DAMAGE_MULTIPLIER = 1.5;

    DamageService damageService;

    private static final Set<EntityDamageEvent.DamageCause> ENABLED_CAUSES = EnumSet.of(
            EntityDamageEvent.DamageCause.CUSTOM,
            EntityDamageEvent.DamageCause.FALL,
            EntityDamageEvent.DamageCause.ENTITY_ATTACK
    );

    @Override
    public void onEvent(T event) {
        var cause = event.getCause();
        var cancelled = !ENABLED_CAUSES.contains(cause);
        if (cancelled) {  // Set only if cancelled
            event.setCancelled(true);
            return;
        }

        switch (cause) {
            case FALL -> event.setDamage(event.getDamage() * FALL_DAMAGE_MULTIPLIER);
            case ENTITY_ATTACK -> {
                if (event instanceof EntityDamageByEntityEvent damageByEntityEvent) {
                    var target = damageByEntityEvent.getEntity();
                    var damager = damageByEntityEvent.getDamager();

                    if (target instanceof Player targetPlayer && damager instanceof Player damagerPlayer) {
                        var targetScpPlayer = targetPlayer.<SCPSessionPlayer>getBungeePlayer();
                        var damageScpPlayer = damagerPlayer.<SCPSessionPlayer>getBungeePlayer();

                        event.setCancelled(true);
                        damageService.damage(targetScpPlayer, damageScpPlayer, event.getDamage());
                    }
                }
            }
        }
    }

}
