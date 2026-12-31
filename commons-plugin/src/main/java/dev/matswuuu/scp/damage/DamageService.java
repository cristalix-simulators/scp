package dev.matswuuu.scp.damage;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.damage.event.PlayerDamageTargetEvent;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.util.NBTUtils;
import dev.matswuuu.scp.util.PlayerUtil;
import net.minecraft.server.v1_12_R1.DamageSource;
import net.minecraft.server.v1_12_R1.EntityLiving;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.UUID;

public class DamageService {

    private final SessionPlayerService playerService;

    public DamageService(SessionPlayerService playerService) {
        this.playerService = playerService;
    }

    public static boolean canDamage(SCPPlayer target, SCPPlayer damager) {
        // SCP 343
        if (target.getStateMap().containsKey(PlayerState.INVULNERABLE)) return false;
        if (damager == null) return true; // Damager - server
        if (NBTUtils.getBoolean(target.getPlayer(), SCPNBT.INVULNERABLE)) return false;

        var targetGroup = target.getRole().getGroup();
        var damagerGroup = damager.getRole().getGroup();
        if (targetGroup.equals(damagerGroup)) return false;

        var tied = target.getStateMap().containsKey(PlayerState.TIED);
        var owner = target.<UUID>getMetadata(SCPNBT.TIED_DATA);
        return damagerGroup.equals(GameClass.SCP) ||
                (!tied || (owner != null && owner.equals(damager.getId())));
    }

    @SuppressWarnings("deprecation")
    public void damage(LivingEntity target, LivingEntity damager,
                       double damage, boolean knockback) {
        if (NBTUtils.getBoolean(target, SCPNBT.INVULNERABLE)) return;

        target.setInvulnerable(false);

        if (damager != null) {
            new EntityDamageByEntityEvent(damager, target, EntityDamageEvent.DamageCause.CUSTOM, damage).callEvent();
            if (damager instanceof Player damagerPlayer) {
                new PlayerDamageTargetEvent(damagerPlayer, damage, target).callEvent();
            }
        }

        if (knockback || !(target instanceof CraftPlayer craftPlayer)) {
            target.damage(damage, damager);
        } else {
            var nmsPlayer = craftPlayer.getHandle();

            var health = target.getHealth() - damage;
            if (health <= 0) {
                nmsPlayer.damageEntity(DamageSource.GENERIC, Float.MAX_VALUE);
                if (damager instanceof Player damagerPlayer) {
                    nmsPlayer.killer = PlayerUtil.getEntity(damagerPlayer);
                }
            } else {
                craftPlayer.health = health;
                nmsPlayer.datawatcher.set(EntityLiving.HEALTH, (float) health);
            }
        }
    }

    public void damage(SCPPlayer gamePlayer, SCPPlayer damager, double damage) {
        if (!canDamage(gamePlayer, damager)) return;

        var targetPlayer = gamePlayer.getPlayer();
        var damagerPlayer = damager == null ? null : damager.getPlayer();
        damage(targetPlayer, damagerPlayer, damage, false);
    }

    public void damage(LivingEntity entity, SCPPlayer damager, double damage) {
        var gamePlayer = playerService.getSessionPlayer(entity.getUniqueId());
        if (gamePlayer == null) {
            damage(entity, damager.getPlayer(), damage, false);
        } else {
            damage(gamePlayer, damager, damage);
        }
    }

    public void damage(LivingEntity entity, UUID damager, double damage) {
        var gamePlayer = playerService.getSessionPlayer(damager);
        damage(entity, gamePlayer, damage);
    }

}
