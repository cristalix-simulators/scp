package dev.matswuuu.scp.plugin.item.menu;

import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.plugin.item.menu.payload.ItemSelectMenuOpenPayload;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemSelectMenu {

    ItemService itemService;
    MessageService messageService;

    public void open(Player player, Collection<ItemGroup> groups) {
        var itemMap = itemService.getItemGroups(groups);
        var payload = new ItemSelectMenuOpenPayload(itemMap);
        messageService.send(player, SCPChannel.ITEM_SELECT_MENU_OPEN, payload);
    }

}
