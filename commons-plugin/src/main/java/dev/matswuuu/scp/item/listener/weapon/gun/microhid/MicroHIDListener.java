package dev.matswuuu.scp.item.listener.weapon.gun.microhid;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.service.weapon.gun.MicroHIDManager;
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
public class MicroHIDListener implements Listener {

    SessionPlayerService playerService;
    MicroHIDManager microHIDManager;

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && Action.RIGHT_CLICK_BLOCK != action) return;

        var player = event.getPlayer();
        if (ItemUtil.getItemType(player).equals(SCPNBT.MICRO_HID_TYPE)) {
            var scpPlayer = playerService.getSessionPlayer(player);
            microHIDManager.useMicroHID(scpPlayer);
        }
    }

}
