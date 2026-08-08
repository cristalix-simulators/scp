package dev.matswuuu.scp.item.service.weapon.gun;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.event.item.weapon.PlayerShootEvent;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.damage.DamageService;
import dev.matswuuu.scp.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.scp.util.*;
import gg.cristalix.wada.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.AxisAlignedBB;
import net.minecraft.server.v1_12_R1.Entity;
import net.minecraft.server.v1_12_R1.Vec3D;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GunService {

    private static final Set<PlayerState> DISABLE_RECHARGE = EnumSet.of(
            PlayerState.HEALING,
            PlayerState.FLASHED,
            PlayerState.GUN_RECHARGING
    );

    Plugin plugin;
    DamageService damageService;

    private boolean canPass(Location location) {
        var block = BlockUtils.getBlock(location);
        if (block == null) return true;
        var blockType = block.getType();
        var id = blockType.getId();
        return (!blockType.isSolid() && id < 3_000) || Constant.BULLET_IGNORE.contains(id);
    }

    private void processShot(SCPPlayer gamePlayer, ItemStack gun,
                             Vector direction, Location startLocation) {
        try {
            var shooter = gamePlayer.getId();
            var radius = NBTUtils.getDouble(gun, SCPNBT.GUN_BULLET_RADIUS);
            var maxDist = NBTUtils.getDouble(gun, SCPNBT.MAX_DISTANCE);
            var stepSize = direction.length() / 10;
            if (stepSize <= 0) return;
            var dir = direction.clone().normalize();

            var world = startLocation.getWorld();
            var candidates = world.getNearbyEntities(startLocation, maxDist, maxDist, maxDist);
            var blockDist = blockStopDistance(world, startLocation, dir, maxDist);

            var location = startLocation.clone();
            var travelled = 0.0;
            while (travelled < blockDist) {
                location.add(dir.clone().multiply(stepSize));
                travelled += stepSize;

                for (var entity : candidates) {
                    if (!(entity instanceof LivingEntity) || entity.getUniqueId().equals(shooter)) continue;

                    var handle = ((CraftLivingEntity) entity).getHandle();
                    var box = handle.getBoundingBox().grow(radius, radius, radius);
                    if (!containsPoint(box, location)) continue;
                    if (!hasLineOfSight(handle, location)) continue;

                    var target = (LivingEntity) entity;
                    var event = new PlayerShootEntityEvent(gamePlayer, target, gun);
                    event.callEvent();
                    damageService.damage(target, gamePlayer, event.getDamage());
                    return;
                }
            }
        } catch (Exception e) {
            log.error("Failed to process shot bullet", e);
        }
    }

    private boolean containsPoint(AxisAlignedBB box, Location location) {
        var x = location.getX();
        var y = location.getY();
        var z = location.getZ();
        return x >= box.getMinX() && x <= box.getMaxX()
                && y >= box.getMinY() && y <= box.getMaxY()
                && z >= box.getMinZ() && z <= box.getMaxZ();
    }

    private double blockStopDistance(World world, Location startLocation, Vector dir, double maxDist) {
        if (!canPass(startLocation)) return 0;

        var x = Math.floor(startLocation.getX());
        var y = Math.floor(startLocation.getY());
        var z = Math.floor(startLocation.getZ());

        var stepX = (int) Math.signum(dir.getX());
        var stepY = (int) Math.signum(dir.getY());
        var stepZ = (int) Math.signum(dir.getZ());

        var tDeltaX = stepX != 0 ? Math.abs(1 / dir.getX()) : Double.POSITIVE_INFINITY;
        var tDeltaY = stepY != 0 ? Math.abs(1 / dir.getY()) : Double.POSITIVE_INFINITY;
        var tDeltaZ = stepZ != 0 ? Math.abs(1 / dir.getZ()) : Double.POSITIVE_INFINITY;

        var tMaxX = stepX > 0 ? (x + 1 - startLocation.getX()) * tDeltaX
                : stepX < 0 ? (startLocation.getX() - x) * tDeltaX
                : Double.POSITIVE_INFINITY;
        var tMaxY = stepY > 0 ? (y + 1 - startLocation.getY()) * tDeltaY
                : stepY < 0 ? (startLocation.getY() - y) * tDeltaY
                : Double.POSITIVE_INFINITY;
        var tMaxZ = stepZ > 0 ? (z + 1 - startLocation.getZ()) * tDeltaZ
                : stepZ < 0 ? (startLocation.getZ() - z) * tDeltaZ
                : Double.POSITIVE_INFINITY;

        var t = 0.0;
        while (t <= maxDist) {
            if (tMaxX < tMaxY) {
                if (tMaxX < tMaxZ) {
                    t = tMaxX;
                    tMaxX += tDeltaX;
                    x += stepX;
                } else {
                    t = tMaxZ;
                    tMaxZ += tDeltaZ;
                    z += stepZ;
                }
            } else {
                if (tMaxY < tMaxZ) {
                    t = tMaxY;
                    tMaxY += tDeltaY;
                    y += stepY;
                } else {
                    t = tMaxZ;
                    tMaxZ += tDeltaZ;
                    z += stepZ;
                }
            }

            if (t > maxDist) return maxDist;
            if (!canPass(new Location(world, x, y, z))) return t;
        }
        return maxDist;
    }

    private boolean hasLineOfSight(Entity entity, Location location) {
        return entity.world.rayTrace(
                new Vec3D(entity.locX, entity.locY + entity.getHeadHeight(), entity.locZ),
                new Vec3D(location.getX(), location.getY(), location.getZ()),
                false,
                true,
                false
        ) == null;
    }

    public void instantShoot(SCPPlayer gamePlayer, ItemStack gun) {
        var player = gamePlayer.getPlayer();

        var bullets = NBTUtils.getInt(gun, SCPNBT.GUN_BULLETS);
        if (bullets == 0) {
            HudUtil.sendMessage(SCPi18n.SCP_ITEM_GUN_NO_BULLETS_IN_GUN, player);
            return;
        }

        gun = NBTUtils.setInt(gun, SCPNBT.GUN_BULLETS, bullets - 1);
        player.getInventory().setItemInMainHand(gun);

        var location = player.getLocation().clone().add(0, 1.25, 0);
        var direction = player.getEyeLocation().getDirection().multiply(3);

        var stateMap = gamePlayer.getStateMap();
        stateMap.put(PlayerState.SHOT_RECENTLY, System.currentTimeMillis() + 3_000);

        new PlayerShootEvent(gamePlayer, gun).callEvent();
        var maxDistance = NBTUtils.getDouble(gun, SCPNBT.MAX_DISTANCE);
        new ModTransfer()
                .writeInt(player.getEntityId())
                .writeDouble(maxDistance)
                .send(SCPChannel.GUN_SHOOT, player.getWorld().getPlayers());

        processShot(gamePlayer, gun, direction, location);
    }

    public void shoot(SCPPlayer scpPlayer, ItemStack gun) {
        if (scpPlayer.getStateMap().containsKey(PlayerState.GUN_RECHARGING)) {
            return;
        }

        var shootCooldown = NBTUtils.getLong(gun, SCPNBT.GUN_SHOOT_COOLDOWN);
        CooldownUtils.execute(scpPlayer.getPlayer(), "gun-shoot", () ->
                instantShoot(scpPlayer, gun), shootCooldown, TimeUnit.MILLISECONDS);
    }

    private boolean isBulletMatch(ItemStack itemStack, String bulletType) {
        var itemName = NBTUtils.getString(itemStack, SCPNBT.NAME);
        var itemType = NBTUtils.getString(itemStack, SCPNBT.TYPE);
        return itemType.equals(SCPNBT.BULLET_TYPE) && itemName.equals(bulletType);
    }

    private int getTotalBullets(Player player, String bulletType) {
        var playerInventory = player.getInventory();

        var totalBullets = 0;
        for (var content : playerInventory.getContents()) {
            if (isBulletMatch(content, bulletType)) {
                totalBullets += content.getAmount();
            }
        }
        return totalBullets;
    }

    public void rechargeGun(SCPPlayer gamePlayer) {
        var player = gamePlayer.getPlayer();

        if (gamePlayer.getStateMap().containsAnyKey(DISABLE_RECHARGE)) {
            HudUtil.sendMessage(SCPi18n.SCP_ITEM_GUN_CAN_NOT_RELOAD, player);
            return;
        }

        var gun = player.getInventory().getItemInMainHand();
        var bulletsCapacity = NBTUtils.getInt(gun, SCPNBT.GUN_BULLETS_CAPACITY);
        if (NBTUtils.getInt(gun, SCPNBT.GUN_BULLETS) == bulletsCapacity) {
            HudUtil.sendMessage(SCPi18n.SCP_ITEM_GUN_MAX_BULLETS, player);
            return;
        }

        var bulletType = NBTUtils.getString(gun, SCPNBT.GUN_BULLET_TYPE);

        var totalBullets = getTotalBullets(player, bulletType);
        if (totalBullets == 0) {
            HudUtil.sendMessage(SCPi18n.SCP_ITEM_GUN_NO_BULLETS, player);
            return;
        }

        var rechargeDuration = NBTUtils.getLong(gun, SCPNBT.GUN_RECHARGE_DURATION);
        var stateMap = gamePlayer.getStateMap();
        var end = System.currentTimeMillis() + rechargeDuration;
        stateMap.put(PlayerState.GUN_RECHARGING, end);
        stateMap.put(PlayerState.SLOT_FOCUSED, end);

        HudUtil.useItem(player, gun, SCPi18n.SCP_GAME_HUD_GUN_RECHARGE, rechargeDuration);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            var newGun = player.getInventory().getItemInMainHand(); // Fix item disappear
            var currentBullets = NBTUtils.getInt(gun, SCPNBT.GUN_BULLETS);

            for (var content : player.getInventory().getContents()) {
                if (!isBulletMatch(content, bulletType)) continue;

                var amount = content.getAmount();
                if (currentBullets + amount > bulletsCapacity) {
                    var required = bulletsCapacity - currentBullets;
                    currentBullets += required;
                    content.setAmount(amount - required);
                } else {
                    currentBullets += amount;
                    content.setAmount(0);
                }
            }

            newGun = NBTUtils.setInt(newGun, SCPNBT.GUN_BULLETS, currentBullets);
            player.getInventory().setItemInMainHand(newGun);
        }, rechargeDuration / 50);
    }

}
