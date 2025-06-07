package dev.matswuuu.scp.lobby.plugin;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.val;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionContext;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.menu.top.data.TopData;
import ru.cristalix.wada.module.menu.top.data.player.PlayerDataTop;
import ru.cristalix.wada.module.menu.top.data.player.PlayerStatisticData;
import ru.cristalix.wada.module.menu.top.data.type.TopType;
import ru.cristalix.wada.module.menu.top.event.GlobalTopRequestEvent;
import ru.cristalix.wada.module.menu.top.event.PlayerStatsRequestEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.UUID;

@Component
public class Test {

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();

        val topMenu = Wada.get().getMenuManager().getTopMenu();
        topMenu.sendSettings(player);
    }

    @GenericEventHandler
    public void onPlayerStatsRequestEvent(PlayerStatsRequestEvent event) {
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
        System.out.println(event);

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
                    System.out.println(context.getId());
                    playersData.add(new PlayerDataTop(
                            pos,
                            context.getId(),
                            context.getTextures(),
                            context.toDisplayName(),
                            "100,000"
                    ));

                    pos++;
                }

                var topdata = new TopData(keyType, playersData);
                topMenu.sendTopData(topdata, player);
            });
//        }
    }

}
