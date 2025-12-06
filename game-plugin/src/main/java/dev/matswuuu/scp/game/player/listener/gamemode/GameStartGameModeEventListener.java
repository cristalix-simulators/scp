package dev.matswuuu.scp.game.player.listener.gamemode;

import dev.matswuuu.scp.game.game.event.GameStartEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.event.player.PlayerJoinEvent;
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
