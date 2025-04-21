package dev.matswuuu.scp.plugin.damage;

import dev.matswuuu.scp.plugin.player.SessionPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.EntityUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.DamageSource;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_12_R1.event.CraftEventFactory;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.springframework.stereotype.Service;
import ru.cristalix.core.util.UtilPlayer;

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

    public void damage(SessionPlayer gamePlayer, SessionPlayer damager, double damage) {
        var targetPlayer = gamePlayer.getPlayer();
        var damagerPlayer = damager.getPlayer();
        // todo: check if players are in one team
        damage(targetPlayer, damagerPlayer, damage);
    }

    public void damage(LivingEntity entity, SessionPlayer damager, double damage) {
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
