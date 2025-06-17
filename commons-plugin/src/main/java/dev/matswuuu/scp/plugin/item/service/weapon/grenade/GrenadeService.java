package dev.matswuuu.scp.plugin.item.service.weapon.grenade;

import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.item.data.weapon.grenade.ThrownGrenade;
import dev.matswuuu.scp.plugin.item.event.item.weapon.GrenadeExplodeEvent;
import dev.matswuuu.scp.plugin.util.EntityUtil;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GrenadeService {

    Set<ThrownGrenade> thrownGrenades = ConcurrentHashMap.newKeySet();
    CooldownService cooldownService;
    Wada wada;

    private void explode(ThrownGrenade grenade) {
        var grenadeEntity = grenade.getEntity();
        grenadeEntity.remove();

        var thrower = Bukkit.getPlayer(grenade.getThrower());
        if (thrower == null) return;

        var location = grenadeEntity.getLocation();
        var radius = grenade.getRadius();
        var entities = EntityUtil.<LivingEntity>getNearbyEntities(location, radius, e ->
                e instanceof LivingEntity livingEntity && livingEntity.hasLineOfSight(grenadeEntity)
        );

        if (!entities.isEmpty()) {
            wada.getHudManager().sendVignette(thrower, Color.LIGHT_GREEN, 2, 0.62);
            new GrenadeExplodeEvent(grenade, entities).callEvent();
        }

        var particle = grenade.getExplosionParticle();
        var particleCount = grenade.getParticleCount();
        var particleLocation = location.clone().add(0, 1, 0);
        location.getWorld().spawnParticle(particle, particleLocation, particleCount);
    }

    @Async
    @Scheduled(fixedRate = 100)
    public void explode() {
        var removed = thrownGrenades.stream()
                .filter(ThrownGrenade::canExplode)
                .peek(this::explode)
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
