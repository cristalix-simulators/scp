package dev.matswuuu.scp.role.listener;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.role.RoleService;
import dev.matswuuu.scp.util.SCPChannel;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class PlayerFlexibleNpcInteractRoleInventoryEventListener implements Listener {

    private final RoleService roleService;
    private final ItemService itemService;
    private final MessageService messageService;

    public PlayerFlexibleNpcInteractRoleInventoryEventListener(RoleService roleService,
                                                               ItemService itemService,
                                                               MessageService messageService) {
        this.roleService = roleService;
        this.itemService = itemService;
        this.messageService = messageService;
    }

    @EventHandler
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (!npc.hasMetadata("role")) return;

        var roleName = npc.getString("role");
        var role = roleService.getRole(roleName);

        var itemMap = new HashMap<Integer, RoleInventoryOpenPayload.InventoryItem>();
        var inventory = role.getInventory();
        for (var i = 0; i < inventory.size(); i++) {
            var item = inventory.get(i);
            var itemStack = itemService.getItemStack(item.getItemId());
            var probability = item.getProbability();
            var inventoryItem = new RoleInventoryOpenPayload.InventoryItem(itemStack, probability);
            itemMap.put(i, inventoryItem);
        }

        var player = event.getPlayer();
        var payload = new RoleInventoryOpenPayload(roleName, itemMap);
        messageService.send(player, SCPChannel.ROLE_INVENTORY_OPEN, payload);
    }

    @Value
    public static class RoleInventoryOpenPayload {

        String roleName;
        Map<Integer, InventoryItem> itemMap;

        @Value
        public static class InventoryItem {

            ItemStack itemStack;
            double probability;

        }
    }

}
