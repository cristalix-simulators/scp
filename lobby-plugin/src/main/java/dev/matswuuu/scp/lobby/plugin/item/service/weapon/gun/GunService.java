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
import org.bukkit.util.Vector;
import org.checkerframework.checker.units.qual.C;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GunService {

    private static final long BULLET_LIFETIME = TimeUnit.SECONDS.toMillis(5);

    Collection<ShotBullet> shotBullets = ConcurrentHashMap.newKeySet();
    CooldownService cooldownService;

    @Async
    @Scheduled(fixedRate = 20)
    public void tick() {
        var iterator = shotBullets.iterator();
        var current = System.currentTimeMillis();

        while (iterator.hasNext()) {
            var bullet = iterator.next();
            if (bullet.getShotTime() < current - BULLET_LIFETIME) {
                iterator.remove();
                continue;
            }

            var location = bullet.getLocation();

            var block = BlockUtils.getBlock(location);
            var blockType = block.getType();
            var id = blockType.getId();
            if ((blockType.isSolid() || id > 3_000) && !Constant.BULLET_IGNORE.contains(id)) {
                iterator.remove();
                continue;
            }

            var stepSize = bullet.getStepSize();
            var direction = bullet.getDirection();
            location.add(direction.clone().normalize().multiply(stepSize));

            location.getNearbyEntities(0.1, 0.1, 0.1).stream()
                    .findFirst()
                    .filter(player -> !player.getUniqueId().equals(bullet.getShooter())) // todo: replace with team mate check
                    .ifPresent(player -> {
                        if (player instanceof Player p) p.damage(1);
                        if (player instanceof Cow c) {
                            c.damage(1);
                        }
                        iterator.remove();
                    });
        }
    }

    private void topilovShoot(Player player) {
        var location = player.getEyeLocation();
        Vector vector = location.getDirection().multiply(3);

        Egg bullet = (Egg) player.getWorld().spawnEntity(player.getLocation().clone().add(0.0, 1.25, 0.0), EntityType.EGG);
        Location currentLocation = location.clone();
        var numSteps = 10;
        double stepSize = vector.length() / numSteps;

        bullet.setVelocity(vector);
        bullet.setShooter(player);
        bullet.setGravity(false);


        while (Constant.BULLET_IGNORE.contains(currentLocation.getBlock().getType().getId()) &&
                currentLocation.distanceSquared(location) < 32 * 32) {

            var nearbyPlayers = currentLocation.getNearbyPlayers(0.1, 0.1, 0.1);
            var nearest = nearbyPlayers.stream()
                    .filter(p -> !p.equals(player))
                    .findFirst()
                    .orElse(null);

            if (nearest != null) {
                if (nearest instanceof Player p) p.damage(1);
                if (nearest instanceof Cow c) {
                    c.damage(1);
                }
                break;
            }

            currentLocation.add(vector.clone().normalize().multiply(stepSize));
        }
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
//            topilovShoot(player);

            var location = player.getLocation().clone().add(0, 1.25, 0);
            var direction = player.getEyeLocation().getDirection().multiply(12);

            var bullet = new ShotBullet(gamePlayer.getId(), direction, location);
            shotBullets.add(bullet);

            new ModTransfer()
                    .writeInt(player.getEntityId())
                    .send(MessageChannel.GUN_SHOOT);

            ModTransferManager.get().sendAll(MessageChannel.GUN_SHOOT, player.getEntityId());
        }, shootCooldown, TimeUnit.MILLISECONDS);
    }

}
