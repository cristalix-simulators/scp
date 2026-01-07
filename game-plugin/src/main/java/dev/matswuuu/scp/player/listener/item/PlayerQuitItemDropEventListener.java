package dev.matswuuu.scp.player.listener.item;

import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerQuitItemDropEventListener
        implements BukkitEventListener<PlayerQuitEvent> {

    @Override
    public void onEvent(PlayerQuitEvent event) {
        var player = event.getPlayer();
        GameUtil.dropItems(player);
    }

}
