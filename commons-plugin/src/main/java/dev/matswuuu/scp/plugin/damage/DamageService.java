package dev.matswuuu.scp.plugin.damage;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.damage.event.PlayerDamageTargetEvent;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.DamageSource;
import net.minecraft.server.v1_12_R1.EntityLiving;
import net.minecraft.server.v1_12_R1.PacketPlayOutAnimation;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftIronGolem;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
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
        if (NBTUtils.getBoolean(target.getPlayer(), SCPNBT.INVULNERABLE)) return false;

        var targetGroup = target.getRole().getGroup();
        var damagerGroup = damager.getRole().getGroup();
        if (targetGroup.equals(damagerGroup)) return false;

        var tied = target.getStateMap().containsKey(PlayerState.TIED);
        var owner = target.<UUID>getMetadata(SCPNBT.TIED_PLAYER_OWNER);
        return damagerGroup.equals(GameClass.SCP) ||
                (!tied || owner.equals(damager.getId()));
    }

    @BukkitSync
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

    @BukkitSync
    public void damage(SCPPlayer gamePlayer, SCPPlayer damager, double damage) {
        if (!canDamage(gamePlayer, damager)) return;

        var targetPlayer = gamePlayer.getPlayer();
        var damagerPlayer = damager == null ? null : damager.getPlayer();
        damage(targetPlayer, damagerPlayer, damage, false);
    }

    @BukkitSync
    public void damage(LivingEntity entity, SCPPlayer damager, double damage) {
        var gamePlayer = playerService.getSessionPlayer(entity.getUniqueId());
        if (gamePlayer == null) {
            damage(entity, damager.getPlayer(), damage, false);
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
