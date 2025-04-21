package dev.matswuuu.scp.lobby.plugin;

import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.game.world.data.GameWorld;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.paper.SprukkitServer;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityEvent;
import org.bukkit.event.hanging.HangingEvent;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class J {

    ItemService itemService;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerPostJoinEvent event) {
        var player = event.getPlayer();

        player.sendMessage(ChatColor.RED + "Привет! На данный момент SCP находится на стадии переписывания и обновления");
        player.sendMessage(ChatColor.RED + "К сожалению, запустить прошлый не представляется возможным");
        player.sendMessage(ChatColor.RED + "На этом сервере переодически будут выходить переписанные или бета механики");
        player.sendMessage("Следить на новостями можно в " + ChatColor.GREEN + "https://discord.gg/pMTgX5Sjur");

        var attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        attribute.setBaseValue(1000);
        player.setHealth(1000);

        itemService.getItemDefinitions().keySet().forEach(e -> {
            var stack = itemService.getItemStack(e);
            event.getPlayer().getInventory().addItem(stack);
        });
    }

}
