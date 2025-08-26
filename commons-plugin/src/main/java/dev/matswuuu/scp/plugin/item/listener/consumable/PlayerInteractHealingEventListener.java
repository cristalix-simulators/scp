package dev.matswuuu.scp.plugin.item.listener.consumable;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.service.consumable.HealingItemService;
import dev.matswuuu.scp.plugin.player.PlayerState;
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
public class PlayerInteractHealingEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    SessionPlayerService playerService;
    HealingItemService healingItemService;

    @Override
    public void onEvent(PlayerInteractEvent event) {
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
