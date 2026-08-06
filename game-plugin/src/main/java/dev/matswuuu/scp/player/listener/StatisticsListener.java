package dev.matswuuu.scp.player.listener;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.damage.event.PlayerDamageTargetEvent;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.player.StatisticsKey;
import org.bukkit.event.entity.PlayerDeathEvent;

public class StatisticsListener implements GameLifecycle {

    @Override
    public void preinitialize(GameSCPArena arena) {
        var context = arena.getContext();
        context.subscribe(PlayerDeathEvent.class, this::onDeath);
        context.subscribe(PlayerDamageTargetEvent.class, this::onDamageTarget);
    }

    public void onDeath(PlayerDeathEvent event) {
        var player = event.getEntity();
        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        scpPlayer.addStatistics(StatisticsKey.DEATHS, 1);

        var killerPlayer = player.getKiller();
        var killer = killerPlayer == null ? null : killerPlayer.<SCPSessionPlayer>getBungeePlayer();
        if (killer != null) {
            killer.addStatistics(StatisticsKey.KILLS, 1);
        }
    }

    public void onDamageTarget(PlayerDamageTargetEvent event) {
        if (!event.isTargetPlayer()) return;

        var damager = event.<SCPSessionPlayer>getSCPPlayer();
        var damage = (int) event.getDamage();
        damager.addStatistics(StatisticsKey.DEALT_DAMAGE, damage);

        var target = event.<SCPSessionPlayer>getTargetPlayer();
        target.addStatistics(StatisticsKey.RECEIVED_DAMAGE, damage);
    }

}
