package dev.matswuuu.scp.target.listener;

import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.target.InventoryService;
import dev.matswuuu.scp.target.TargetEntityService;
import dev.matswuuu.scp.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.scp.item.menu.ItemSelectMenu;
import dev.matswuuu.scp.util.NBTUtils;
import gg.cristalix.wada.common.world.collision.data.CollisionState;
import gg.cristalix.wada.component.zone.event.PlayerZoneCollisionEvent;
import org.bukkit.attribute.Attribute;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Set;

public class TargetEventListener implements Listener {

    private final InventoryService inventoryService;
    private final TargetEntityService targetEntityService;
//    private final GuideService guideService;
    private final ItemSelectMenu itemSelectMenu;

    public TargetEventListener(InventoryService inventoryService,
                               TargetEntityService targetEntityService,
                               ItemSelectMenu itemSelectMenu) {
        this.inventoryService = inventoryService;
        this.targetEntityService = targetEntityService;
        this.itemSelectMenu = itemSelectMenu;
    }

    @EventHandler
    public void onEvent(PlayerZoneCollisionEvent event) {
        if (!event.getZone().hasMetadata("targetZone")) return;

        var player = event.getPlayer();
        var state = event.getState();
        if (state == CollisionState.JOIN) {
            inventoryService.clear(player);
        } else {
            inventoryService.restore(player);
        }
    }

    @EventHandler
    public void onEvent(PlayerQuitEvent event) {
        var player = event.getPlayer();
        inventoryService.clear(player);
    }

    @EventHandler
    public void onEvent(PlayerInteractAtEntityEvent event) {
        var entity = event.getRightClicked();
        if (!NBTUtils.getBoolean(entity, "target")) return;

        var player = event.getPlayer();
        itemSelectMenu.open(player, Set.of(ItemGroup.GRENADE, ItemGroup.GUN));
    }

    @EventHandler
    public void onEvent(PlayerShootEntityEvent event) {
        var target = event.getTarget();
        if (!NBTUtils.getBoolean(target, "target")) return;

        var gamePlayer = event.<SCPGamePlayer>getGamePlayer();
//        guideService.completeRequirement(gamePlayer, Guide.SHOOT_TARGET, 1);
    }

    @EventHandler
    public void onEvent(EntityDeathEvent event) {
        var entity = event.getEntity();
        if (!targetEntityService.isTrackingEntity(entity)) return;

        event.setCancelled(true);
        event.setDroppedExp(0);
        event.getDrops().clear();
        event.setShouldPlayDeathSound(false);

        var attribute = entity.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        event.setReviveHealth(attribute.getBaseValue());
    }

}
