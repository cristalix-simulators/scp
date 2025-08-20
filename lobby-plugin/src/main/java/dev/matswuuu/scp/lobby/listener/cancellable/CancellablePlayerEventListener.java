package dev.matswuuu.scp.lobby.listener.cancellable;

import com.destroystokyo.paper.event.player.*;
import com.destroystokyo.paper.loottable.LootableInventoryReplenishEvent;
import dev.declario.paper.PlayerPostLoginEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import net.diamondden.api.AsyncPreLoginEvent;
import net.diamondden.api.PreAsyncPlayerJoinEvent;
import net.diamondden.api.event.PlayerFertilizePlantEvent;
import net.diamondden.api.event.PlayerSaveEvent;
import net.diamondden.event.PlayerItemInteractionEvent;
import org.bukkit.GameMode;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.*;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;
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
            PlayerItemInteractionEvent.class,
            PlayerArmorStandManipulateEvent.class,
            PlayerAttemptPickupItemEvent.class,
            PlayerBedEnterEvent.class,
            PlayerBucketEmptyEvent.class,
            PlayerBucketFillEvent.class,
            PlayerDropItemEvent.class,
            PlayerEditBookEvent.class,
            PlayerFishEvent.class,
            PlayerSwapHandItemsEvent.class,
            PlayerInteractEvent.class,
            PlayerItemConsumeEvent.class,
            PlayerItemDamageEvent.class,
            PlayerItemMendEvent.class,
            PlayerPickupArrowEvent.class,
            PlayerPortalEvent.class,
            PlayerShearEntityEvent.class,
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
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public void onEvent(T event) {
        var cancelled = CANCELLABLE_EVENTS.contains(event.getClass())
                && event.getPlayer().getGameMode() != GameMode.CREATIVE;
        if (cancelled) {  // Set only if cancelled
            event.setCancelled(true);
        }
    }

}
