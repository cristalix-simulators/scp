package dev.matswuuu.scp.lobby.target.listener;

import dev.matswuuu.scp.lobby.target.InventoryService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitTargetEventListener
        implements BukkitEventListener<PlayerQuitEvent> {

    InventoryService inventoryService;

    @Override
    public void onEvent(PlayerQuitEvent event) {
        var player = event.getPlayer();
        inventoryService.clear(player);
    }

}
