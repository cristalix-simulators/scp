package dev.matswuuu.scp.game.plugin.listener.cancellable;

import com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent;
import com.destroystokyo.paper.event.player.PlayerPickupExperienceEvent;
import com.destroystokyo.paper.event.player.PlayerReadyArrowEvent;
import com.destroystokyo.paper.event.player.PlayerTeleportEndGatewayEvent;
import com.destroystokyo.paper.loottable.LootableInventoryReplenishEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import net.diamondden.api.event.PlayerFertilizePlantEvent;
import net.diamondden.api.event.PlayerSaveEvent;
import net.diamondden.event.PlayerItemInteractionEvent;
import org.bukkit.GameMode;
import org.bukkit.event.Cancellable;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class CancellableInventoryEventListener<T extends InventoryEvent & Cancellable>
        implements BukkitEventListener<T> {

    private static final Set<Class<?>> CANCELLABLE_EVENTS = Set.of(
            CraftItemEvent.class,
            EnchantItemEvent.class,
            InventoryOpenEvent.class,
            PrepareItemEnchantEvent.class
    );
    @Override
    public void onEvent(T event) {
        var player = event.getView().getPlayer();
        var survival = player.getGameMode() != GameMode.CREATIVE;
        var cancelled = CANCELLABLE_EVENTS.contains(event.getClass()) && survival;

        if (event instanceof InventoryClickEvent clickEvent) {
            if (clickEvent.getSlot() == 40) cancelled = survival;
        }

        if (cancelled) {  // Set only if cancelled
            event.setCancelled(true);
        }
    }
}
