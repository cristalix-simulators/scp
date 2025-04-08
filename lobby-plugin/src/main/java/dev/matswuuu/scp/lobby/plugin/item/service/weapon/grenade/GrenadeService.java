package dev.matswuuu.scp.lobby.plugin.item.service.weapon.grenade;

import dev.matswuuu.scp.lobby.plugin.SCPGamePlayer;
import dev.matswuuu.scp.lobby.plugin.item.data.weapon.grenade.ThrownGrenade;
import dev.matswuuu.scp.lobby.plugin.item.event.item.weapon.GrenadeExplodeEvent;
import dev.matswuuu.scp.lobby.plugin.util.EntityUtil;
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

    Set<ThrownGrenade> thrownGrenade = ConcurrentHashMap.newKeySet();
    CooldownService cooldownService;
    Wada wada;

    private void explode(ThrownGrenade grenade) {
        var grenadeEntity = grenade.getEntity();
        var location = grenadeEntity.getLocation();
        var radius = grenade.getRadius();

        var entities = EntityUtil.getNearbyEntities(location, radius, e ->
                !(e instanceof LivingEntity livingEntity) || livingEntity.hasLineOfSight(grenadeEntity)
        );

        thrownGrenade.remove(grenade);
        grenadeEntity.remove();

        if (!entities.isEmpty()) {
            var thrower = Bukkit.getPlayer(grenade.getThrower());
            wada.getHudManager().sendVignette(thrower, Color.LIGHT_GREEN, 2, 0.62);
        }

        var particle = grenade.getExplosionParticle();
        var particleCount = grenade.getParticleCount();
        var particleLocation = location.clone().add(0, 1, 0);
        location.getWorld().spawnParticle(particle, particleLocation, particleCount);

        new GrenadeExplodeEvent(grenade, entities).callEvent();
    }

    @Async
    @Scheduled(fixedRate = 100)
    public void explode() {
        var removed = thrownGrenade.stream()
                .filter(ThrownGrenade::canExplode)
                .peek(this::explode)
                .collect(Collectors.toSet());
        thrownGrenade.removeAll(removed);
    }

    public void throwGrenade(SCPGamePlayer gamePlayer) {
        cooldownService.cacheExecute(gamePlayer, "grenade-throw", () -> {
            var player = gamePlayer.getPlayer();
            var spawmLocation = player.getLocation().clone().add(0, 1.25, 0);

            var grenadeEntity = spawmLocation.getWorld().spawn(spawmLocation, Item.class);
            var itemStack = player.getInventory().getItemInMainHand();
            var thrownGrenade = new ThrownGrenade(player.getUniqueId(), grenadeEntity, itemStack);

            grenadeEntity.setItemStack(itemStack);
            grenadeEntity.setPickupDelay(150);
            var direction = player.getEyeLocation().getDirection().multiply(thrownGrenade.getSpeed());
            grenadeEntity.setVelocity(direction);

            this.thrownGrenade.add(thrownGrenade);
        }, 1, TimeUnit.SECONDS);
    }

}
