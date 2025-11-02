package dev.matswuuu.scp.lobby.target.listener;

import dev.matswuuu.scp.lobby.target.InventoryService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.common.world.collision.data.CollisionState;
import gg.cristalix.wada.component.zone.event.PlayerZoneCollisionEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerZoneCollisionTargetEventListener
        implements BukkitEventListener<PlayerZoneCollisionEvent> {

    InventoryService inventoryService;

    @Override
    public void onEvent(PlayerZoneCollisionEvent event) {
        if (!event.getZone().hasMetadata("target-zone")) return;

        var player = event.getPlayer();
        var state = event.getState();
        if (state == CollisionState.JOIN) {
            inventoryService.clear(player);
        } else {
            inventoryService.restore(player);
        }
    }

}
