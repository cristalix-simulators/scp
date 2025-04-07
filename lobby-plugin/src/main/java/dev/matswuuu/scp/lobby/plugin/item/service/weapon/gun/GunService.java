package dev.matswuuu.scp.lobby.plugin.item.service.weapon.gun;

import dev.matswuuu.scp.item.Gun;
import dev.matswuuu.scp.lobby.plugin.Costyl;
import dev.matswuuu.scp.lobby.plugin.SCPGamePlayer;
import dev.matswuuu.scp.lobby.plugin.item.data.weapon.gun.ShotBullet;
import dev.matswuuu.scp.util.Constant;
import dev.matswuuu.scp.util.MessageChannel;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import dev.matswuuu.sprukkit.util.WorldUtil;
import gg.cristalix.core.addon.DMaterial;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_12_R1.ChunkProviderServer;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityTeleport;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;
import org.checkerframework.checker.units.qual.C;
import org.springframework.aop.interceptor.SimpleAsyncUncaughtExceptionHandler;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.w3c.dom.Text;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GunService {

    Collection<ShotBullet> shotBullets = ConcurrentHashMap.newKeySet();
    CooldownService cooldownService;

    private boolean canPass(Location location) {
        var block = BlockUtils.getBlock(location);
        if (block == null) return true;
        var blockType = block.getType();
        var id = blockType.getId();
        return (!blockType.isSolid() && id < 3_000) || Constant.BULLET_IGNORE.contains(id);
    }

    @SuppressWarnings("deprecated")
    @Async
    @Scheduled(fixedRate = 20)
    public void tick() {
        for (var bullet : shotBullets) {
            var startLocation = bullet.getLocation();
            var location = startLocation.clone();
            var direction = bullet.getDirection();
            var stepSize = bullet.getStepSize();
            var shooter = bullet.getShooter();

            while (canPass(location) &&
                    startLocation.distanceSquared(location) < 32 * 32) {
                location.add(direction.clone().normalize().multiply(stepSize));

                var target = location.getNearbyPlayers(0.1, 0.1, 0.1).stream()
                        .filter(p -> !p.getUniqueId().equals(shooter))
                        .findFirst()
                        .orElse(null);
                if (target != null) {
                    var damager = Bukkit.getPlayer(shooter);
                    target.damage(1);
                    new EntityDamageByEntityEvent(damager, target, EntityDamageEvent.DamageCause.CUSTOM, 1).callEvent();
                    break;
                }
            }
        }

        shotBullets.clear();
    }

    public boolean hasGun(Player player) {
        var itemStack = player.getInventory().getItemInMainHand();
        var type = NBTUtils.getString(itemStack, "type");
        return type != null && type.equals(Gun.TYPE);
    }

    public void shoot(SCPGamePlayer gamePlayer) {
        var player = gamePlayer.getPlayer();

        var gun = player.getInventory().getItemInMainHand();
        var shootCooldown = NBTUtils.getLong(gun, Gun.SHOOT_COOLDOWN);

        cooldownService.cacheExecute(gamePlayer, "gun-shoot", () -> {
            var location = player.getLocation().clone().add(0, 1.25, 0);
            var direction = player.getEyeLocation().getDirection().multiply(3);

            var bullet = new ShotBullet(gamePlayer.getId(), direction, location);
            shotBullets.add(bullet);

            ModTransferManager.get().sendAll(MessageChannel.GUN_SHOOT, player.getEntityId());
        }, shootCooldown, TimeUnit.MILLISECONDS);
    }

}
