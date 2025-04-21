package dev.matswuuu.scp.plugin.player.listener;

import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    SessionPlayerService playerService;

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var playerId = event.getPlayer().getUniqueId();
        playerService.addSessionPlayer(playerId);
    }

}
