package dev.matswuuu.scp.lobby.plugin.listener.cancellable;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.bukkit.GameMode;
import org.bukkit.event.Cancellable;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryEvent;
import org.springframework.stereotype.Component;

@Component
public class CancellableInventoryEventListener<T extends InventoryEvent & Cancellable>
        implements BukkitEventListener<T> {

    @Override
    public void onEvent(T event) {
        var player = event.getView().getPlayer();
        event.setCancelled(player.getGameMode() != GameMode.CREATIVE);
    }
}
