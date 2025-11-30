package dev.matswuuu.scp.game.player.listener.item;

import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerAttemptPickupItemEventListener implements BukkitEventListener<PlayerAttemptPickupItemEvent> {

    @Override
    public void onEvent(PlayerAttemptPickupItemEvent event) {
        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getPlayer());
        if (!scpPlayer.getRole().isCanPickupItems()) {
            event.setCancelled(true);
        }
        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            event.setCancelled(true);
        }
    }

}
