package dev.matswuuu.scp.game.player.listener.statistics;

import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.damage.event.PlayerDamageTargetEvent;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.springframework.stereotype.Component;

@Component
public class PlayerDamageTargetStatisticsEventListener
        implements BukkitEventListener<PlayerDamageTargetEvent> {

    @Override
    public void onEvent(PlayerDamageTargetEvent event) {
        if (!event.isTargetPlayer()) return;

        var damager = event.<SCPSessionPlayer>getSCPPlayer();
        var damage = (int) event.getDamage();
        damager.addStatistics(StatisticsKey.DEALT_DAMAGE, damage);

        var target = event.<SCPSessionPlayer>getTargetPlayer();
        target.addStatistics(StatisticsKey.RECEIVED_DAMAGE, damage);
    }

}
