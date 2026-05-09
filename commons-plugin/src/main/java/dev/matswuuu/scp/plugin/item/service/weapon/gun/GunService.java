package dev.matswuuu.scp.plugin.item.service.weapon.gun;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.event.item.weapon.PlayerShootEvent;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.item.data.weapon.gun.ShotBullet;
import dev.matswuuu.scp.plugin.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.EntityUtil;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.scp.util.Constant;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.Entity;
import net.minecraft.server.v1_12_R1.Vec3D;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.EnumSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GunService {

    private static final Set<PlayerState> DISABLE_RECHARGE = EnumSet.of(
            PlayerState.HEALING,
            PlayerState.FLASHED,
            PlayerState.GUN_RECHARGING
    );

    Collection<ShotBullet> shotBullets = ConcurrentHashMap.newKeySet();
    SessionPlayerService playerService;
    SchedulerService schedulerService;
    CooldownService cooldownService;
    DamageService damageService;

    private boolean canPass(Location location) {
        var block = BlockUtils.getBlock(location);
        if (block == null) return true;
        var blockType = block.getType();
        var id = blockType.getId();
        return (!blockType.isSolid() && id < 3_000) || Constant.BULLET_IGNORE.contains(id);
    }

    @BukkitScheduled(fixedRate = 100)
    public void tick() {
        try {
            for (var bullet : shotBullets) {
                try {
                    var shooter = bullet.getShooter();
                    var gun = bullet.getGun();
                    var radius = NBTUtils.getDouble(gun, SCPNBT.GUN_BULLET_RADIUS);
                    var maxDistance = Math.pow(NBTUtils.getDouble(gun, SCPNBT.MAX_DISTANCE), 2);
                    var direction = bullet.getDirection();
                    var stepSize = direction.length() / 10;
                    if (stepSize <= 0) continue;

                    var startLocation = bullet.getLocation();
                    var location = startLocation.clone();

                    while (canPass(location) &&
                            startLocation.distanceSquared(location) < maxDistance) {
                        location.add(direction.clone().normalize().multiply(stepSize));

                        try {
                            var target = location.getNearbyEntitiesByType(LivingEntity.class, radius).stream()
                                    .filter(p -> !p.getUniqueId().equals(shooter))
                                    .filter(p -> hasLineOfSight(((CraftLivingEntity) p).getHandle(), location))
                                    .findFirst()
                                    .orElse(null);
                            if (target != null) {
                                var gamePlayer = playerService.getSessionPlayer(shooter);
                                if (gamePlayer == null) break;

                                var event = new PlayerShootEntityEvent(gamePlayer, target, gun);
                                event.callEvent();
                                damageService.damage(target, gamePlayer, event.getDamage());
                                break;
                            }
                        } catch (NoSuchElementException ignored) {
                        }
                    }
                } catch (Exception e) {
                    log.error("Failed to process shot bullet", e);
                }
            }
        } finally {
            shotBullets.clear();
        }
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

        var clone = ItemUtil.clone(gun, itemStack -> itemStack.setAmount(1));
        var bullet = new ShotBullet(gamePlayer.getId(), clone, direction, location);
        shotBullets.add(bullet);

        var stateMap = gamePlayer.getStateMap();
        stateMap.put(PlayerState.SHOT_RECENTLY, System.currentTimeMillis() + 3_000);

        new PlayerShootEvent(gamePlayer, gun).callEvent();
        var maxDistance = NBTUtils.getDouble(gun, SCPNBT.MAX_DISTANCE);
        ModTransferManager.get().sendAll(SCPChannel.GUN_SHOOT, player.getWorld(),
                player.getEntityId(), maxDistance);
    }

    public void shoot(SCPPlayer scpPlayer, ItemStack gun) {
        if (scpPlayer.getStateMap().containsKey(PlayerState.GUN_RECHARGING)) {
            return;
        }

        var shootCooldown = NBTUtils.getLong(gun, SCPNBT.GUN_SHOOT_COOLDOWN);
        cooldownService.cacheExecute(scpPlayer, "gun-shoot", () ->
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

        schedulerService.runTaskLater(() -> {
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
