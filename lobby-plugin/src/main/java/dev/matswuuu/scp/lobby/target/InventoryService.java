package dev.matswuuu.scp.lobby.target;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryService {

    Map<UUID, ItemStack[]> items = new HashMap<>();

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

    public void invalidate(Player player) {
        items.remove(player.getUniqueId());
    }

}
