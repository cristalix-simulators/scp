package dev.matswuuu.scp.item.listener.weapon.gun;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.scp.item.service.weapon.gun.GunService;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.util.ItemUtil;
import dev.matswuuu.scp.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GunListener implements Listener {

    SessionPlayerService playerService;
    GunService gunService;

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        var player = event.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        if (ItemUtil.getItemType(itemStack).equals(SCPNBT.GUN_TYPE)) {
            var scpPlayer = playerService.getSessionPlayer(player);
            gunService.shoot(scpPlayer, itemStack);
        }
    }

    @EventHandler
    public void onInteractAtEntity(PlayerInteractAtEntityEvent event) {
        var player = event.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        if (ItemUtil.getItemType(itemStack).equals(SCPNBT.GUN_TYPE)) {
            var scpPlayer = playerService.getSessionPlayer(player);
            gunService.shoot(scpPlayer, itemStack);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onShoot(PlayerShootEntityEvent event) {
        if (event.getDamage() != -1) return;

        var gun = event.getGun();
        var damage = NBTUtils.getInt(gun, SCPNBT.GUN_DAMAGE);
        event.setDamage(damage);
    }

    @EventHandler
    public void onShootMGF(PlayerShootEntityEvent event) {
        var gun = event.getGun();
        if (!NBTUtils.getString(gun, SCPNBT.NAME).equals("fr-mg-0")) return;

        if (!(event.getTarget() instanceof Player targetPlayer)) {
            var nbtKey = "mg-fr-0-%s-damage".formatted(GameClass.CHAOS);
            var damage = NBTUtils.getInt(gun, nbtKey);
            event.setDamage(damage);
            return;
        }

        var target = playerService.getSessionPlayer(targetPlayer);
        var nbtKey = "mg-fr-0-%s-damage".formatted(target.getRole().getGroup());
        var damage = NBTUtils.getInt(gun, nbtKey);
        event.setDamage(damage);
    }

    @EventHandler
    public void onShootShotgun(PlayerShootEntityEvent event) {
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
