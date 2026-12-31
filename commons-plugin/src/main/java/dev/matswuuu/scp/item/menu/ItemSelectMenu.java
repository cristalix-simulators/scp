package dev.matswuuu.scp.item.menu;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.menu.payload.ItemSelectMenuOpenPayload;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.util.NBTUtils;
import dev.matswuuu.scp.util.SCPChannel;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class ItemSelectMenu {

    private static final Duration SESSION_TTL = Duration.ofMinutes(1);

    private final ItemService itemService;
    private final MessageService messageService;
    private final Map<UUID, Session> sessions = new HashMap<>();

    public ItemSelectMenu(ItemService itemService, MessageService messageService) {
        this.itemService = itemService;
        this.messageService = messageService;
    }

    public void open(Player player, Collection<ItemGroup> groups) {
        var itemMap = itemService.getItemGroups(groups);
        var allowedItems = itemMap.values().stream()
                .flatMap(Collection::stream)
                .map(itemStack -> NBTUtils.getString(itemStack, SCPNBT.NAME))
                .collect(Collectors.toSet());
        var payload = new ItemSelectMenuOpenPayload(itemMap);
        messageService.send(player, SCPChannel.ITEM_SELECT_MENU_OPEN, payload);
        sessions.put(player.getUniqueId(),
                new Session(allowedItems, System.currentTimeMillis() + SESSION_TTL.toMillis()));
    }

    public boolean canSelect(Player player, String itemName) {
        var session = sessions.get(player.getUniqueId());
        if (session == null || session.expiresAt() < System.currentTimeMillis()) {
            sessions.remove(player.getUniqueId());
            return false;
        }
        return session.allowedItems().contains(itemName);
    }

    public void consume(Player player) {
        sessions.remove(player.getUniqueId());
    }

    private record Session(Set<String> allowedItems, long expiresAt) {
    }

}
