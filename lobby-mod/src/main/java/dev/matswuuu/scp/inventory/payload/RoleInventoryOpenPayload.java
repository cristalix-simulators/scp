package dev.matswuuu.scp.inventory.payload;

import dev.xdark.clientapi.item.ItemStack;
import lombok.Value;

import java.util.Map;

@Value
public class RoleInventoryOpenPayload {

    String roleName;
    Map<Integer, InventoryItem> itemMap;

    @Value
    public static class InventoryItem {

        ItemStack itemStack;
        double probability;

    }

}
