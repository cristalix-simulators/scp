package dev.matswuuu.scp.item.listener.scp;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.item.service.scp.SCP268Manager;
import dev.matswuuu.scp.item.service.scp.SCP428VManager;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.util.ItemUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCPItemListener implements Listener {

    SessionPlayerService playerService;
    SCP207Manager scp207Manager;
    SCP268Manager scp268Manager;
    SCP428VManager scp428VManager;

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && Action.RIGHT_CLICK_BLOCK != action) return;

        var player = event.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        var itemType = ItemUtil.getItemType(itemStack);
        if (itemType.equals(SCPNBT.SCP_207)) {
            var gamePlayer = playerService.getSessionPlayer(player);
            scp207Manager.addEffect(gamePlayer, itemStack);
        } else if (itemType.equals(SCPNBT.SCP_268)) {
            var gamePlayer = playerService.getSessionPlayer(player);
            scp268Manager.activate(gamePlayer, itemStack);
        } else if (itemType.equals(SCPNBT.SCP_428_V)) {
            var gamePlayer = playerService.getSessionPlayer(player);
            scp428VManager.travel(gamePlayer, itemStack);
        }
    }

}
