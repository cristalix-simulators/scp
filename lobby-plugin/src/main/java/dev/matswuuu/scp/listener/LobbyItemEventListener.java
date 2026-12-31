package dev.matswuuu.scp.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class LobbyItemEventListener implements Listener {

    private final Map<Integer, RegisteredItem> items = new HashMap<>();

    public void registerItem(int slot, ItemStack itemStack, Predicate<Player> condition, Consumer<Player> callback) {
        items.put(slot, new RegisteredItem(itemStack, condition, callback));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var inventory = player.getInventory();
        inventory.clear();
        inventory.setArmorContents(null);

        for (var entry : items.entrySet()) {
            var item = entry.getValue();
            if (item.condition() != null && !item.condition().test(player)) continue;
            inventory.setItem(entry.getKey(), item.stack());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        var player = event.getPlayer();
        var slot = player.getInventory().getHeldItemSlot();
        var item = items.get(slot);
        if (item == null) return;

        if (item.condition() != null && !item.condition().test(player)) return;
        if (!player.getInventory().getItem(slot).equals(item.stack())) return;

        event.setCancelled(true);
        item.callback().accept(player);
    }

    private record RegisteredItem(ItemStack stack, Predicate<Player> condition, Consumer<Player> callback) {
    }

}
