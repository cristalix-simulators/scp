package dev.matswuuu.scp.game.player.listener.gamemode;

import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.GameMode;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerJoinGameModeEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setFlySpeed(0);
    }

}
