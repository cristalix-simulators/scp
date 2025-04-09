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
public class PlayerShootEntityShotgunEventListener
        implements BukkitEventListener<PlayerShootEntityEvent> {

    @Override
    public void onEvent(PlayerShootEntityEvent event) {
        var gun = event.getGun();
        if (!NBTUtils.getString(gun, ItemNBT.NAME).equals("shotgun")) return;

        var gamePlayer = event.getGamePlayer();
        var target = event.getTarget();
        var maxDistance = NBTUtils.getDouble(gun, ItemNBT.GUN_MAX_DISTANCE);
        var maxDamage = NBTUtils.getInt(gun, ItemNBT.SHOTGUN_MAX_DAMAGE);

        var distance = target.getLocation().distanceSquared(gamePlayer.getPlayer().getLocation());
        var damagePercent = 1 - distance / Math.pow(maxDistance, 2);
        event.setDamage(Math.max(0, maxDamage * damagePercent));
    }

}
