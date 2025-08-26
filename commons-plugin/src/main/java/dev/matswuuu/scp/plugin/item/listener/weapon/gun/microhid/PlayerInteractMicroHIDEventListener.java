package dev.matswuuu.scp.plugin.item.listener.weapon.gun.microhid;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.service.weapon.gun.MicroHIDManager;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractMicroHIDEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    SessionPlayerService playerService;
    MicroHIDManager microHIDManager;

    @Override
    public void onEvent(PlayerInteractEvent event) {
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
