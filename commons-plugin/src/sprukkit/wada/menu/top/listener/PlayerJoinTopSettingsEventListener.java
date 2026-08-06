package dev.matswuuu.sprukkit.wada.menu.top.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinTopSettingsEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    Wada wada;

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        wada.getMenuManager().getTopMenu().sendSettings(player);
    }

}
