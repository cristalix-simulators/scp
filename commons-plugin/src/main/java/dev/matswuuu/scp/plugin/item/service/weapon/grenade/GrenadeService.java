package dev.matswuuu.scp.plugin.item.service.weapon.grenade;

import dev.matswuuu.scp.plugin.item.data.weapon.grenade.ThrownGrenade;
import dev.matswuuu.scp.plugin.item.event.item.weapon.GrenadeExplodeEvent;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.EntityUtil;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.vignette.data.Vignette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GrenadeService {

    Set<ThrownGrenade> thrownGrenades = ConcurrentHashMap.newKeySet();
    CooldownService cooldownService;
    SessionPlayerService playerService;
    Wada wada;

    private void explode(ThrownGrenade grenade) {
        var grenadeEntity = grenade.getEntity();
        grenadeEntity.remove();

        var thrower = Bukkit.getPlayer(grenade.getThrower());
        if (thrower == null) return;
        var throwerPlayer = playerService.getSessionPlayer(thrower);
        var throwerGroup = throwerPlayer.getRole().getGroup();

        var location = grenadeEntity.getLocation();
        var radius = grenade.getRadius();
        var entities = EntityUtil.<LivingEntity>getNearbyEntities(location, radius, e -> {
            if (!(e instanceof LivingEntity livingEntity)) return false;
            if (livingEntity.equals(thrower)) return false;
            if (!livingEntity.hasLineOfSight(grenadeEntity)) return false;

            if (livingEntity instanceof Player player) {
                var targetPlayer = playerService.getSessionPlayer(player);
                var targetGroup = targetPlayer.getRole().getGroup();
                return !targetGroup.equals(throwerGroup);
            }

            return true;
        });

        if (!entities.isEmpty()) {
            var vignette = Vignette.builder()
                    .color(Palette.GREEN_LIGHT)
                    .alpha(0.62)
                    .duration(2)
                    .build();
            wada.getVignetteHighlighter().show(vignette, thrower);
            new GrenadeExplodeEvent(grenade, entities).callEvent();
        }

        var particle = grenade.getExplosionParticle();
        var particleCount = grenade.getParticleCount();
        var particleLocation = location.clone().add(0, 1, 0);
        location.getWorld().spawnParticle(particle, particleLocation, particleCount);
    }

    @BukkitScheduled(fixedRate = 100)
    public void explode() {
        var removed = thrownGrenades.stream()
                .filter(grenade -> !grenade.getEntity().isValid() || grenade.canExplode())
                .peek(grenade -> {
                    if (!grenade.getEntity().isValid()) return;

                    try {
                        explode(grenade);
                    } catch (Exception e) {
                        grenade.getEntity().remove();
                        log.error("Failed to explode grenade", e);
                    }
                })
                .collect(Collectors.toSet());
        thrownGrenades.removeAll(removed);
    }

    public void throwGrenade(SCPPlayer gamePlayer) {
        cooldownService.cacheExecute(gamePlayer, "grenade-throw", () -> {
            var player = gamePlayer.getPlayer();
            var spawmLocation = player.getLocation().clone().add(0, 1.25, 0);

            var itemStack = player.getInventory().getItemInMainHand();
            var clone = ItemUtil.clone(itemStack, v -> v.setAmount(1));
            var grenadeEntity = spawmLocation.getWorld().spawn(spawmLocation, Item.class);
            grenadeEntity.setItemStack(clone);
            grenadeEntity.setPickupDelay(150);

            var thrownGrenade = new ThrownGrenade(player.getUniqueId(), grenadeEntity, clone);
            var direction = player.getEyeLocation().getDirection().multiply(thrownGrenade.getSpeed());
            grenadeEntity.setVelocity(direction);

            thrownGrenades.add(thrownGrenade);
            itemStack.setAmount(itemStack.getAmount() - 1);
        }, 1, TimeUnit.SECONDS);
    }

}
