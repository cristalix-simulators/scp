package dev.matswuuu.scp.item.tyingdevice;

import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public record TyingData(UUID playerId,
                        UUID targetId,
                        ItemStack itemStack,
                        int inventorySlot,
                        long finishTime,
                        float playerOriginalSpeed,
                        float targetOriginalSpeed) {

}
