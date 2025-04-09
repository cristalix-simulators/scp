package dev.matswuuu.scp.lobby.plugin.item.listener.weapon.gun.shoot;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.damage.DamageService;
import dev.matswuuu.scp.lobby.plugin.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
public class PlayerShootEntityEventListener
        implements BukkitEventListener<PlayerShootEntityEvent> {

    @Override
    public void onEvent(PlayerShootEntityEvent event) {
        if (event.getDamage() != -1) return;

        var gun = event.getGun();
        var damage = NBTUtils.getInt(gun, ItemNBT.GUN_DAMAGE);
        event.setDamage(damage);
    }

}
