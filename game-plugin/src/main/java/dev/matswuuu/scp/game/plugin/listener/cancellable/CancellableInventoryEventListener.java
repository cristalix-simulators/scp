package dev.matswuuu.scp.lobby.plugin.listener.cancellable;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import net.minecraft.server.v1_12_R1.World;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

@Component
public class CancellableInventoryEventListener<T extends InventoryEvent & Cancellable>
        implements BukkitEventListener<T> {

    @Override
    public void onEvent(T event) {
        var player = event.getView().getPlayer();
        var cancelled = player.getGameMode() != GameMode.CREATIVE;
        if (cancelled) {  // Set only if cancelled
            event.setCancelled(true);
        }
    }
}
