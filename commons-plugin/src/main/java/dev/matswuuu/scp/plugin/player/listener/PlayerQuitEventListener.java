package dev.matswuuu.scp.plugin.player.listener;

import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitEventListener
        implements BukkitEventListener<PlayerQuitEvent> {

    SessionPlayerService playerService;

    @Override
    public void onEvent(PlayerQuitEvent event) {
        var playerId = event.getPlayer().getUniqueId();
        playerService.removeSessionPlayer(playerId);
    }

}
