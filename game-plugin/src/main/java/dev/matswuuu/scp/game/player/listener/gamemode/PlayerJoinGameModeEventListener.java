package dev.matswuuu.scp.game.player.listener.gamemode;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.bukkit.GameMode;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerJoinGameModeEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
//        player.setGameMode(GameMode.ADVENTURE);
        player.setGameMode(GameMode.CREATIVE);
    }

}
