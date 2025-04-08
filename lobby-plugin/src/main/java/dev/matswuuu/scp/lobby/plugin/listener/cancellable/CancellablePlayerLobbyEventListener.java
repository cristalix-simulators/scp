package dev.matswuuu.scp.lobby.plugin.listener.cancellable;

import com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.multiarena.annotation.condition.ConditionalOnArenaMode;
import org.bukkit.GameMode;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.*;
import org.springframework.stereotype.Component;

import java.util.function.Predicate;

@ConditionalOnArenaMode
@Component
public class CancellablePlayerLobbyEventListener {

    private static final Predicate<HumanEntity> PREDICATE =
            human -> human.getGameMode() != GameMode.CREATIVE;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onPlayerInteract(PlayerInteractEvent event) {
        event.setCancelled(PREDICATE.test(event.getPlayer()));
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        event.setCancelled(PREDICATE.test(event.getPlayer()));
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onPlayerAttemptPickupItem(PlayerAttemptPickupItemEvent event) {
        event.setCancelled(PREDICATE.test(event.getPlayer()));
    }

    @GenericEventHandler
    private void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event) {
        event.setCancelled(PREDICATE.test(event.getPlayer()));
    }

    @GenericEventHandler
    public void onCraftItemEvent(CraftItemEvent event) {
        event.setCancelled(PREDICATE.test(event.getWhoClicked()));
    }

    @GenericEventHandler
    private void onPlayerArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        event.setCancelled(PREDICATE.test(event.getPlayer()));
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onInventoryClick(InventoryClickEvent event) {
//        event.setCancelled(PREDICATE.test(event.getWhoClicked()));
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onInventoryDrag(InventoryDragEvent event) {
//        event.setCancelled(PREDICATE.test(event.getWhoClicked()));
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onPlayerStatisticIncrement(PlayerStatisticIncrementEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onPlayerAdvancementCriterionGrant(PlayerAdvancementCriterionGrantEvent event) {
        event.setCancelled(true);
    }

}