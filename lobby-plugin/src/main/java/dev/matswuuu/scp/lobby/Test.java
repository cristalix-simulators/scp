package dev.matswuuu.scp.lobby;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.NBTUtils;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.common.item.ItemBuilder;
import gg.cristalix.wada.component.menu.top.data.TopData;
import gg.cristalix.wada.component.menu.top.data.player.PlayerDataTop;
import gg.cristalix.wada.component.menu.top.data.player.PlayerStatisticData;
import gg.cristalix.wada.component.menu.top.data.type.TopType;
import gg.cristalix.wada.component.menu.top.event.GlobalTopRequestEvent;
import gg.cristalix.wada.component.menu.top.event.PlayerStatsRequestEvent;
import lombok.val;
import net.minecraft.server.v1_12_R1.EntityArmorStand;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionContext;
import ru.cristalix.core.permissions.IPermissionService;
import gg.cristalix.wada.Wada;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.UUID;

@Component
public class Test {

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();

        val topMenu = Wada.get().getMenuManager().getTopMenu();
        topMenu.sendSettings(player);
    }

    @GenericEventHandler
    public void onPlayerStatsRequestEvent(PlayerStatsRequestEvent event) {
//        Wada.get()

        var player = event.getPlayer();
        var whoRequestId = event.getWhoRequestId();
        var fields = event.getFields();

        var topMenu = Wada.get().getMenuManager().getTopMenu();

        var keyType = fields.getOrDefault(TopType.KEY, "");

//        if (keyType.equals("SKY_WARS")) {
            IPermissionService.get().getPermissionContext(whoRequestId).whenComplete((context, throwable) -> {
                if (context == null || throwable != null) return;

                var stats = new HashMap<String, String>();

                for (int i = 0; i < 40; i++) {
                    stats.put("Убийств " + i, "100,00" + i);
                }

                var playerData = new PlayerStatisticData(
                        context.getId(),
                        context.getRawUsername(),
                        context.toDisplayName(),
                        stats
                );

                topMenu.sendStatsData(playerData, player);
            });
//        }
    }

    @GenericEventHandler
    public void onGlobalTopRequestEvent(GlobalTopRequestEvent event) {
        var player = event.getPlayer();
        var fields = event.getFields();

        var topMenu = Wada.get().getMenuManager().getTopMenu();


        var keyType = fields.getOrDefault(TopType.KEY, "");

        var contentString = "Убийств";

//        if (keyType.equals("SKY_WARS")) {
            var uuids = Arrays.asList(
                    UUID.fromString("f3d2e648-91b1-11ed-bb13-1cb72cb014ae")
            );

            IPermissionService.get().getPermissionContextList(uuids).thenAccept((contexts) -> {
                var playersData = new ArrayList<PlayerDataTop>();

                var pos = 1;
                for (IPermissionContext context : contexts) {
                    playersData.add(
                            PlayerDataTop.builder()
                                    .position(pos)
                                    .playerId(context.getId())
                                    .textures(context.getTextures())
                                    .displayName(context.toDisplayName())
                                    .statValue("123123")
                                    .build()
                    );
                    pos++;
                }

                var topdata = new TopData(keyType, playersData);
                topMenu.sendTopData(topdata, player);
            });
//        }
    }

}
