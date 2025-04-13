package dev.matswuuu.scp.lobby.plugin;

import dev.matswuuu.scp.lobby.plugin.item.service.ItemService;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.game.world.data.GameWorld;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import ru.cristalix.core.display.DisplayService;
import ru.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class J {

    GameWorldService gameWorldService;
    ItemService itemService;
    Wada wada;

    @PostConstruct
    public void a() {
        for (GameWorld value : gameWorldService.getGameWorlds().values()) {
            var loc = new Location(value.getWorld(), 0, 101, 0);
            var e = value.getWorld().spawnEntity(loc, EntityType.COW);
            e.setGravity(false);
            e.setSilent(true);
            e.setCustomNameVisible(true);
            e.setCustomName("МИШЕНЬ");
        }

        wada.getHealthDisplayModule().enableEntityDamageDisplay(true, (damage) ->
                "&c-%s &r\uE19A".formatted(damage.intValue())
        );
    }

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
