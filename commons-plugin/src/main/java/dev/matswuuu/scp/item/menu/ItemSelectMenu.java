package dev.matswuuu.scp.item.menu;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.item.menu.payload.ItemSelectMenuOpenPayload;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.util.SCPChannel;
import org.bukkit.entity.Player;

import java.util.Collection;

public class ItemSelectMenu {

    private final ItemService itemService;
    private final MessageService messageService;

    public ItemSelectMenu(ItemService itemService, MessageService messageService) {
        this.itemService = itemService;
        this.messageService = messageService;
    }

    public void open(Player player, Collection<ItemGroup> groups) {
        var itemMap = itemService.getItemGroups(groups);
        var payload = new ItemSelectMenuOpenPayload(itemMap);
        messageService.send(player, SCPChannel.ITEM_SELECT_MENU_OPEN, payload);
    }

}
