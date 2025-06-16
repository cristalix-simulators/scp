package dev.matswuuu.scp.game.player.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import org.bukkit.GameMode;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.util.ProfileUtil;

@Component
public class PlayerJoinGameModeEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        player.setGameMode(GameMode.ADVENTURE);

        System.out.println(ProfileUtil.getProperties(player.getPlayerProfile(), "scp.role"));
    }

}
