package dev.matswuuu.scp.plugin.player.listener;

import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryEvent;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SlotFocusedEventListener<T extends Event & Cancellable>
        implements BukkitEventListener<T> {

    private static final Set<Class<?>> CANCELLABLE_EVENTS = Set.of(
            InventoryClickEvent.class,
            PlayerDropItemEvent.class,
            PlayerItemHeldEvent.class,
            PlayerSwapHandItemsEvent.class
    );

    SessionPlayerService playerService;

    @Override
    public void onEvent(T event) {
        if (!CANCELLABLE_EVENTS.contains(event.getClass())) return;

        Player player = null;
        if (event instanceof PlayerEvent playerEvent) {
            player = playerEvent.getPlayer();
        } else if (event instanceof InventoryEvent inventoryEvent) {
            player = (Player) inventoryEvent.getView().getPlayer();
        }

        if (player != null) {
            var scpPlayer = playerService.getSessionPlayer(player);
            if (scpPlayer == null) return;

            if (scpPlayer.getStateMap().containsKey(PlayerState.SLOT_FOCUSED)) {
                event.setCancelled(true);
            }
        }
    }

}
