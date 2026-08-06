package dev.matswuuu.scp.player.listener;

import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SessionPlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SlotFocusedEventListener implements Listener {

    SessionPlayerService playerService;

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        cancelIfFocused((Player) event.getView().getPlayer(), event);
    }

    @EventHandler
    public void onDropItem(PlayerDropItemEvent event) {
        cancelIfFocused(event.getPlayer(), event);
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        cancelIfFocused(event.getPlayer(), event);
    }

    @EventHandler
    public void onSwapHandItems(PlayerSwapHandItemsEvent event) {
        cancelIfFocused(event.getPlayer(), event);
    }

    private void cancelIfFocused(Player player, Cancellable event) {
        var scpPlayer = playerService.getSessionPlayer(player);
        if (scpPlayer == null) return;

        if (scpPlayer.getStateMap().containsKey(PlayerState.SLOT_FOCUSED)) {
            event.setCancelled(true);
        }
    }

}
