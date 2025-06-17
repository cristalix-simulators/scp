package dev.matswuuu.scp.game;

import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CostylTest {

    ItemService itemService;

    @GenericEventHandler
    public void on(PlayerJoinEvent event) {
//        var player = event.getPlayer();
//        player.sendMessage(ChatColor.RED + "Привет! На данный момент SCP находится на стадии переписывания и обновления");
//        player.sendMessage(ChatColor.RED + "К сожалению, запустить прошлый не представляется возможным");
//        player.sendMessage(ChatColor.RED + "На этом сервере переодически будут выходить переписанные или бета механики");
//        player.sendMessage(ChatColor.RED + "Следить на новостями можно в " + ChatColor.GREEN + "https://discord.gg/pMTgX5Sjur");
//
//        var attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
//        attribute.setBaseValue(1000);
//        player.setHealth(1000);
//
//        itemService.getItemDefinitions().keySet().forEach(e -> {
//            var stack = itemService.getItemStack(e);
//            event.getPlayer().getInventory().addItem(stack);
//        });
    }

}
