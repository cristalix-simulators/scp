package dev.matswuuu.scp.game.player.listener.gamemode;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.bukkit.GameMode;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerDeathGameModeEventListener
        implements BukkitEventListener<PlayerDeathEvent> {

    @Override
    public void onEvent(PlayerDeathEvent event) {
        var player = event.getEntity();
//        player.setGameMode(GameMode.SPECTATOR);
    }

}
