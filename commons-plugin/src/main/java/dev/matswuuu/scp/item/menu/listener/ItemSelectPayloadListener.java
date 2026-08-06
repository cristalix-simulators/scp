package dev.matswuuu.scp.item.menu.listener;

import dev.matswuuu.scp.item.menu.payload.ItemSelectPayload;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.PayloadListener;
import org.bukkit.entity.Player;

public class ItemSelectPayloadListener implements PayloadListener<ItemSelectPayload> {

    private final ItemService itemService;

    public ItemSelectPayloadListener(ItemService itemService) {
        this.itemService = itemService;
    }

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
