package dev.matswuuu.scp.plugin.item.service.weapon.gun;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.item.data.weapon.gun.ShotBullet;
import dev.matswuuu.scp.plugin.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.util.Constant;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GunService {

    private static final Set<PlayerState> DISABLE_RELOAD = EnumSet.of(
            PlayerState.HEALING,
            PlayerState.FLASHED
    );

    Collection<ShotBullet> shotBullets = ConcurrentHashMap.newKeySet();
    SessionPlayerService playerService;
    CooldownService cooldownService;
    DamageService damageService;

    private boolean canPass(Location location) {
        var block = BlockUtils.getBlock(location);
        if (block == null) return true;
        var blockType = block.getType();
        var id = blockType.getId();
        return (!blockType.isSolid() && id < 3_000) || Constant.BULLET_IGNORE.contains(id);
    }

    @Async
    @Scheduled(fixedRate = 20)
    public void tick() {
        for (var bullet : shotBullets) {
            var shooter = bullet.getShooter();
            var gun = bullet.getGun();
            var radius = NBTUtils.getDouble(gun, ItemNBT.GUN_BULLET_RADIUS);
            var maxDistance = NBTUtils.getDouble(gun, ItemNBT.MAX_DISTANCE);
            var direction = bullet.getDirection();
            var stepSize = direction.length() / 10;

            var startLocation = bullet.getLocation();
            var location = startLocation.clone();

            while (canPass(location) &&
                    startLocation.distanceSquared(location) < maxDistance * maxDistance) {
                location.add(direction.clone().normalize().multiply(stepSize));

                var target = location.getNearbyEntitiesByType(LivingEntity.class, radius).stream()
                        .filter(p -> !p.getUniqueId().equals(shooter))
                        .findFirst()
                        .orElse(null);
                if (target != null) {
                    var gamePlayer = playerService.getSessionPlayer(shooter);
                    var event = new PlayerShootEntityEvent(gamePlayer, target, gun);
                    event.callEvent();
                    damageService.damage(target, gamePlayer, event.getDamage());
                    break;
                }
            }
        }

        shotBullets.clear();
    }

    public void instantShoot(SCPPlayer gamePlayer) {
        var player = gamePlayer.getPlayer();
        var gun = player.getInventory().getItemInMainHand();
        var bullets = NBTUtils.getInt(gun, ItemNBT.GUN_BULLETS);
        if (bullets == 0) return;

        NBTUtils.setInt(gun, ItemNBT.GUN_BULLETS, bullets - 1);

        var location = player.getLocation().clone().add(0, 1.25, 0);
        var direction = player.getEyeLocation().getDirection().multiply(3);

        var bullet = new ShotBullet(gamePlayer.getId(), gun, direction, location);
        shotBullets.add(bullet);

        var stateMap = gamePlayer.getStateMap();
        stateMap.put(PlayerState.SHOT_RECENTLY, System.currentTimeMillis() + 3_000);
        ModTransferManager.get().sendAll(SCPChannel.GUN_SHOOT, player.getWorld(),
                player.getEntityId(), gun);
    }

    public void shoot(SCPPlayer gamePlayer) {
        var player = gamePlayer.getPlayer();
        var gun = player.getInventory().getItemInMainHand();
        var shootCooldown = NBTUtils.getLong(gun, ItemNBT.GUN_SHOOT_COOLDOWN);

        cooldownService.cacheExecute(gamePlayer, "gun-shoot", () ->
                instantShoot(gamePlayer), shootCooldown, TimeUnit.MILLISECONDS);
    }

    public void reloadGun(SCPPlayer gamePlayer) {
        if (gamePlayer.getStateMap().containsAnyKey(DISABLE_RELOAD)) {
            // todo: send message
            return;
        }
    }

}
