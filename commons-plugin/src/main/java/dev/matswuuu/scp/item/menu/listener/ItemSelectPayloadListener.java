package dev.matswuuu.scp.item.menu.listener;

import dev.matswuuu.scp.item.menu.ItemSelectMenu;
import dev.matswuuu.scp.item.menu.payload.ItemSelectPayload;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.PayloadListener;
import org.bukkit.entity.Player;

public class ItemSelectPayloadListener implements PayloadListener<ItemSelectPayload> {

    private final ItemService itemService;
    private final ItemSelectMenu itemSelectMenu;

    public ItemSelectPayloadListener(ItemService itemService, ItemSelectMenu itemSelectMenu) {
        this.itemService = itemService;
        this.itemSelectMenu = itemSelectMenu;
    }

    @Override
    public String getChannel() {
        return SCPChannel.ITEM_SELECT;
    }

    @Override
    public void onMessage(Player player, ItemSelectPayload message) {
        var itemName = message.getItemName();
        if (!itemSelectMenu.canSelect(player, itemName)) return;

        var itemStack = itemService.getItemStack(itemName);
        player.getInventory().addItem(itemStack);
        itemSelectMenu.consume(player);
    }

}
