package dev.matswuuu.scp.plugin.item.listener.scp;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.service.scp.SCP268Manager;
import dev.matswuuu.scp.plugin.item.service.scp.SCP428VManager;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractSCP268EventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    SessionPlayerService playerService;
    SCP268Manager scp268Manager;

    @Override
    public void onEvent(PlayerInteractEvent event) {
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && Action.RIGHT_CLICK_BLOCK != action) return;

        var player = event.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        if (ItemUtil.getItemType(itemStack).equals(ItemNBT.SCP_268)) {
            var gamePlayer = playerService.getSessionPlayer(player);
            scp268Manager.activate(gamePlayer, itemStack);
        }
    }

}
