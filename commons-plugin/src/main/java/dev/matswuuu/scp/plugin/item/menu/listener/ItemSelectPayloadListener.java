package dev.matswuuu.scp.plugin.item.menu.listener;

import dev.matswuuu.scp.plugin.item.menu.payload.ItemSelectPayload;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemSelectPayloadListener
        implements PayloadListener<ItemSelectPayload> {

    ItemService itemService;

    @Override
    public String getChannel() {
        return SCPChannel.ITEM_SELECT;
    }

    @Override
    public void onMessage(Player player, ItemSelectPayload message) {
        var itemName = message.getItemName();
        var itemStack = itemService.getItemStack(itemName);
        player.getInventory().addItem(itemStack);
    }

}
