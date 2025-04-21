package dev.matswuuu.scp.plugin.item.listener.weapon.grenade;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.item.event.item.weapon.GrenadeExplodeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.LivingEntity;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GrenadeExplodeDamageEventListener
        implements BukkitEventListener<GrenadeExplodeEvent> {

    DamageService damageService;

    @Override
    public void onEvent(GrenadeExplodeEvent event) {
        var grenade = event.getThrownGrenade();
        var itemStack = grenade.getItemStack();
        if (!NBTUtils.hasKey(itemStack, ItemNBT.FRAG_GRENADE_MAX_DAMAGE)) return;

        var thrower = grenade.getThrower();
        var grenadeLocation = grenade.getEntity().getLocation();
        var maxDamage = NBTUtils.getInt(itemStack, ItemNBT.FRAG_GRENADE_MAX_DAMAGE);

        for (var entity : event.getVictims()) {
            var distance = entity.getLocation().distanceSquared(grenadeLocation);
            var damagePercent = 1 - distance / Math.pow(grenade.getRadius(), 2);
            var damage = maxDamage * damagePercent;
            if (damage >= 1) {
                damageService.damage(entity, thrower, damage);
            }
        }
    }

}
