package dev.matswuuu.scp.plugin.damage;

import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.annotation.scheduling.UnsafeBukkitSync;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.CommandKill;
import net.minecraft.server.v1_12_R1.DamageSource;
import net.minecraft.server.v1_12_R1.EntityLiving;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_12_R1.event.CraftEventFactory;
import org.bukkit.craftbukkit.v1_12_R1.util.CraftMagicNumbers;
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

    public static boolean canDamage(SCPPlayer target, SCPPlayer damager) {
        // SCP 343
        if (target.getStateMap().containsKey(PlayerState.INVULNERABLE)) return false;
        if (damager == null) return true; // Damager - server

        var targetGroup = target.getRole().getGroup();
        var damagerGroup = damager.getRole().getGroup();
        return !damagerGroup.equals(targetGroup);
    }

    @BukkitSync
    @SuppressWarnings("deprecation")
    public void damage(LivingEntity target, LivingEntity damager,
                       double damage, boolean knockback) {
        target.setInvulnerable(false);

        if (damager != null) {
            new EntityDamageByEntityEvent(damager, target, EntityDamageEvent.DamageCause.CUSTOM, damage).callEvent();
        }

        if (knockback) {
            target.damage(damage);
        } else {
            var craftPlayer = (CraftPlayer) target;
            var nmsPlayer = craftPlayer.getHandle();

            var health = target.getHealth() - damage;
            if (health <= 0) {
                nmsPlayer.damageEntity(DamageSource.GENERIC, Float.MAX_VALUE);
            } else {
                craftPlayer.health = health;
                nmsPlayer.datawatcher.set(EntityLiving.HEALTH, (float) health);
            }
        }
    }

    @BukkitSync
    public void damage(SCPPlayer gamePlayer, SCPPlayer damager, double damage) {
        if (!canDamage(gamePlayer, damager)) return;

        var targetPlayer = gamePlayer.getPlayer();
        var damagerPlayer = damager == null ? null : damager.getPlayer();
        damage(targetPlayer, damagerPlayer, damage, true);
    }

    @BukkitSync
    public void damage(LivingEntity entity, SCPPlayer damager, double damage) {
        var gamePlayer = playerService.getSessionPlayer(entity.getUniqueId());
        if (gamePlayer == null) {
            damage(entity, damager.getPlayer(), damage, true);
        } else {
            damage(gamePlayer, damager, damage);
        }
    }

    @BukkitSync
    public void damage(LivingEntity entity, UUID damager, double damage) {
        var gamePlayer = playerService.getSessionPlayer(damager);
        damage(entity, gamePlayer, damage);
    }

}
