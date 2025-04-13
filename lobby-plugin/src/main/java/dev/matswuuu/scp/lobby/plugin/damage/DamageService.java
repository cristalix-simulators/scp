package dev.matswuuu.scp.lobby.plugin.damage;

import com.google.common.collect.ImmutableMap;
import dev.matswuuu.scp.lobby.plugin.Costyl;
import dev.matswuuu.scp.lobby.plugin.SCPGamePlayer;
import dev.matswuuu.scp.lobby.plugin.util.EntityUtil;
import net.minecraft.server.v1_12_R1.EntityLiving;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

@Service
public class DamageService {

    @SuppressWarnings("deprecation")
    public void damage(LivingEntity target, LivingEntity damager, double damage) {
        new EntityDamageByEntityEvent(damager, target, EntityDamageEvent.DamageCause.CUSTOM, damage).callEvent();
        target.damage(damage);
    }

    public void damage(SCPGamePlayer gamePlayer, SCPGamePlayer damager, double damage) {
        var targetPlayer = gamePlayer.getPlayer();
        var damagerPlayer = damager.getPlayer();
        // todo: check if players are in one team
        damage(targetPlayer, damagerPlayer, damage);
    }

    public void damage(LivingEntity entity, SCPGamePlayer damager, double damage) {
        var gamePlayer = Costyl.players.get(entity.getUniqueId());
        if (gamePlayer == null) {
            damage(entity, damager.getPlayer(), damage);
        } else {
            damage(gamePlayer, damager, damage);
        }
    }

    public void damage(LivingEntity entity, UUID damager, double damage) {
        var gamePlayer = Costyl.players.get(damager);
        damage(entity, gamePlayer, damage);
    }

}
