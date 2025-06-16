package dev.matswuuu.scp.plugin.damage;

import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.springframework.stereotype.Service;

import java.util.UUID;

@BukkitSync
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DamageService {

    SessionPlayerService playerService;

    @SuppressWarnings("deprecation")
    public void damage(LivingEntity target, LivingEntity damager, double damage) {
        new EntityDamageByEntityEvent(damager, target, EntityDamageEvent.DamageCause.CUSTOM, damage).callEvent();
        target.setInvulnerable(false);
        target.damage(damage);
    }

    public void damage(SCPPlayer gamePlayer, SCPPlayer damager, double damage) {
        var targetPlayer = gamePlayer.getPlayer();
        var damagerPlayer = damager.getPlayer();
        var targetGroup = targetPlayer.getRole().getGroup();
        var damagerGroup = damagerPlayer.getRole().getGroup();
        if (!targetGroup.equals(damagerGroup)) {
            damage(targetPlayer, damagerPlayer, damage);
        }
    }

    public void damage(LivingEntity entity, SCPPlayer damager, double damage) {
        var gamePlayer = playerService.getSessionPlayer(entity.getUniqueId());
        if (gamePlayer == null) {
            damage(entity, damager.getPlayer(), damage);
        } else {
            damage(gamePlayer, damager, damage);
        }
    }

    public void damage(LivingEntity entity, UUID damager, double damage) {
        var gamePlayer = playerService.getSessionPlayer(damager);
        damage(entity, gamePlayer, damage);
    }

}
