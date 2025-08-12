package dev.matswuuu.scp.game.listener.cancellable;

import com.destroystokyo.paper.event.player.*;
import com.destroystokyo.paper.loottable.LootableInventoryReplenishEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import net.diamondden.api.event.PlayerFertilizePlantEvent;
import net.diamondden.api.event.PlayerSaveEvent;
import net.diamondden.event.PlayerItemInteractionEvent;
import org.bukkit.GameMode;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.*;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class CancellablePlayerEventListener<T extends PlayerEvent & Cancellable>
        implements BukkitEventListener<T> {

    private static final Set<Class<?>> CANCELLABLE_EVENTS = Set.of(
            PlayerAdvancementCriterionGrantEvent.class,
            PlayerPickupExperienceEvent.class,
            PlayerReadyArrowEvent.class,
            PlayerTeleportEndGatewayEvent.class,
            LootableInventoryReplenishEvent.class,
            PlayerFertilizePlantEvent.class,
            PlayerSaveEvent.class,
            PlayerArmorStandManipulateEvent.class,
            PlayerBedEnterEvent.class,
            PlayerBucketEmptyEvent.class,
            PlayerBucketFillEvent.class,
            PlayerEditBookEvent.class,
            PlayerFishEvent.class,
            PlayerInteractEntityEvent.class,
            PlayerInteractAtEntityEvent.class,
            PlayerItemConsumeEvent.class,
            PlayerItemDamageEvent.class,
            PlayerItemMendEvent.class,
            PlayerPickupArrowEvent.class,
            PlayerPortalEvent.class,
            PlayerShearEntityEvent.class,
            PlayerSwapHandItemsEvent.class,
            PlayerStatisticIncrementEvent.class
    );

    @Override
    public Set<String> getIgnoredEvents() {
        return Set.of(
                PlayerHandshakeEvent.class.getName(),
                PlayerLoginEvent.class.getName()
        );
    }

    @Override
    public void onEvent(T event) {
        var player = event.getPlayer();
        var creative = player.getGameMode() == GameMode.CREATIVE;
        var cancelled = CANCELLABLE_EVENTS.contains(event.getClass()) && !creative;
        if (cancelled) {  // Set only if cancelled
            event.setCancelled(true);
        }
    }

}
