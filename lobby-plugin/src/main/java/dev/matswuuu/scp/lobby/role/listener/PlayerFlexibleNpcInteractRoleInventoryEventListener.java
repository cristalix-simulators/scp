package dev.matswuuu.scp.lobby.role.listener;

import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.item.ItemBuilder;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.entity.data.glowing.EntityGlowing;
import gg.cristalix.wada.component.entity.data.glowing.EntityGlowingFlag;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import gg.cristalix.wada.transfer.ModTransfer;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PacketDataSerializer;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerFlexibleNpcInteractRoleInventoryEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    RoleService roleService;
    ItemService itemService;
    MessageService messageService;

    @Override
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

    @JsonPayload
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
