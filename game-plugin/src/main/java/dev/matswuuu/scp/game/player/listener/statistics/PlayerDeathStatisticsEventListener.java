package dev.matswuuu.scp.game.player.listener.statistics;

import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.damage.event.PlayerDamageTargetEvent;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerDeathStatisticsEventListener
        implements BukkitEventListener<PlayerDeathEvent> {

    @Override
    public void onEvent(PlayerDeathEvent event) {
        var player = event.getEntity();
        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
        scpPlayer.addStatistics(StatisticsKey.DEATHS, 1);

        var killer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player.getKiller());
        if (killer != null) {
            killer.addStatistics(StatisticsKey.KILLS, 1);
        }
    }

}
