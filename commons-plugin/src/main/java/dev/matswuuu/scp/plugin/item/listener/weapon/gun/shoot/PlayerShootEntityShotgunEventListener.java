package dev.matswuuu.scp.plugin.item.listener.weapon.gun.shoot;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import org.springframework.stereotype.Component;

@Component
public class PlayerShootEntityShotgunEventListener
        implements BukkitEventListener<PlayerShootEntityEvent> {

    @Override
    public void onEvent(PlayerShootEntityEvent event) {
        var gun = event.getGun();
        if (!NBTUtils.getString(gun, SCPNBT.NAME).equals("shotgun")) return;

        var gamePlayer = event.getGamePlayer();
        var target = event.getTarget();
        var maxDistance = NBTUtils.getDouble(gun, SCPNBT.MAX_DISTANCE);
        var maxDamage = NBTUtils.getInt(gun, SCPNBT.SHOTGUN_MAX_DAMAGE);

        var distance = target.getLocation().distanceSquared(gamePlayer.getPlayer().getLocation());
        var damagePercent = 1 - distance / Math.pow(maxDistance, 2);
        event.setDamage(Math.max(0, maxDamage * damagePercent));
    }

}
