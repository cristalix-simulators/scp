package dev.matswuuu.scp.game.item.camouflage.listener;

import dev.matswuuu.scp.game.item.camouflage.CamouflageManager;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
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
public class PlayerInteractCamouflageEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    SessionPlayerService playerService;
    CamouflageManager camouflageManager;

    @Override
    public void onEvent(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && Action.RIGHT_CLICK_BLOCK != action) return;

        var player = event.getPlayer();
        var scpPlayer = playerService.getSessionPlayer(player);

        var itemStack = player.getInventory().getItemInMainHand();
        if (!ItemUtil.getItemType(itemStack).equals(SCPNBT.CAMOUFLAGE_TYPE)) return;

        var enabled = NBTUtils.getBoolean(itemStack, SCPNBT.CAMOUFLAGE_STATE);
        if (!enabled) {
            camouflageManager.open(scpPlayer, itemStack);
        } else {
            camouflageManager.disable(scpPlayer);
        }
    }

}
