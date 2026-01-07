package dev.matswuuu.scp.player.listener.gamemode;

import dev.matswuuu.scp.game.event.GameStartEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.springframework.stereotype.Component;

@Component
public class GameStartGameModeEventListener
        implements BukkitEventListener<GameStartEvent> {

    @Override
    public void onEvent(GameStartEvent event) {
        var arena = event.getArena();
        for (var player : arena.getPlayers()) {
            player.setFlySpeed(0.2F);
            player.setAllowFlight(false);
        }
    }

}
