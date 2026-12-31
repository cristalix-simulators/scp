package dev.matswuuu.scp.item.listener.consumable;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.service.consumable.HealingItemService;
import dev.matswuuu.scp.player.PlayerState;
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
public class ConsumableListener implements Listener {

    SessionPlayerService playerService;
    HealingItemService healingItemService;

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && Action.RIGHT_CLICK_BLOCK != action) return;

        var player = event.getPlayer();
        var gamePlayer = playerService.getSessionPlayer(player);

        var stateMap = gamePlayer.getStateMap();
        if (stateMap.containsKey(PlayerState.SLOT_FOCUSED)) return;

        if (ItemUtil.getItemType(player).equals(SCPNBT.HEALING_TYPE)) {
            healingItemService.heal(gamePlayer);
        }
    }

}
