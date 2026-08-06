package dev.matswuuu.scp.target;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class InventoryService {

    private final Map<UUID, ItemStack[]> items = new HashMap<>();

    public void clear(Player player) {
        var inventory = player.getInventory();
        items.put(player.getUniqueId(), inventory.getContents());
        inventory.clear();
    }

    public void restore(Player player) {
        var contents = items.remove(player.getUniqueId());
        if (contents == null) return;
        player.getInventory().setContents(contents);
    }

}
