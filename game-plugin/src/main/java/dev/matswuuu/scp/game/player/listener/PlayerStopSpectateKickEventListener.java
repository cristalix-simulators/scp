package dev.matswuuu.scp.game.player.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.springframework.stereotype.Component;
import ru.cristalix.core.spectate.event.PlayerStopSpectateEvent;

@Component
public class PlayerStopSpectateKickEventListener
        implements BukkitEventListener<PlayerStopSpectateEvent> {

    @Override
    public void onEvent(PlayerStopSpectateEvent event) {
        var player = event.getPlayer();
        player.kickPlayer("No reason to stay here");
    }

}
