package dev.matswuuu.scp.listener.cancellable;

import com.destroystokyo.paper.event.block.BeaconEffectEvent;
import com.destroystokyo.paper.event.entity.*;
import com.destroystokyo.paper.event.player.*;
import com.destroystokyo.paper.loottable.LootableInventoryReplenishEvent;
import net.diamondden.api.event.PlayerFertilizePlantEvent;
import net.diamondden.api.event.PlayerSaveEvent;
import net.diamondden.event.PlayerItemInteractionEvent;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.BrewingStandFuelEvent;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.*;
import org.spigotmc.event.entity.EntityDismountEvent;
import org.spigotmc.event.entity.EntityMountEvent;

public class CancellableEventListener implements Listener {

    @EventHandler
    public void on(EndermanAttackPlayerEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EndermanEscapeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityPathfindEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityTeleportEndGatewayEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityZapEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(ExperienceOrbMergeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(ProjectileCollideEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(WitchConsumePotionEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(WitchReadyPotionEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(WitchThrowPotionEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(CreeperPowerEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EnderDragonChangePhaseEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityAirChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityBreakDoorEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityBreedEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityChangeBlockEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityCombustEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityCreatePortalEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityExplodeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityInteractEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityPickupItemEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityPortalEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityPortalExitEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityRegainHealthEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityResurrectEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityShootBowEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityTameEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityTargetEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityTeleportEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityToggleGlideEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(ExpBottleEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(ExplosionPrimeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(FireworkExplodeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(FoodLevelChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(LingeringPotionSplashEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(PigZapEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(PotionSplashEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(ProjectileHitEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(ProjectileLaunchEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(SheepDyeWoolEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(SheepRegrowWoolEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(SlimeSplitEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(SpawnerSpawnEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(VillagerAcquireTradeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(VillagerReplenishTradeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(PlayerUnleashEntityEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityDismountEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityMountEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(HangingBreakEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(HangingPlaceEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BeaconEffectEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockBreakEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockBurnEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockDamageEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockDispenseEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockExplodeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockFadeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockFormEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockFromToEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockGrowEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockIgniteEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockMultiPlaceEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockPhysicsEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockPistonExtendEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockPistonRetractEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockPlaceEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BlockSpreadEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(CauldronLevelChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(LeavesDecayEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(NotePlayEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(SignChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BrewEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(BrewingStandFuelEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(FurnaceBurnEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(FurnaceSmeltEvent event) {
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerAdvancementCriterionGrantEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerPickupExperienceEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerReadyArrowEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerTeleportEndGatewayEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(LootableInventoryReplenishEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerFertilizePlantEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerSaveEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerItemInteractionEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerArmorStandManipulateEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerAttemptPickupItemEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerBedEnterEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerBucketEmptyEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerBucketFillEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerDropItemEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerEditBookEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerFishEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerSwapHandItemsEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerInteractEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerItemConsumeEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerItemDamageEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerItemMendEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerPickupArrowEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerPortalEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerShearEntityEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerStatisticIncrementEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void on(InventoryClickEvent event) {
        if (event.getView().getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void on(InventoryDragEvent event) {
        if (event.getView().getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void on(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.CUSTOM &&
                event.getEntity() instanceof Player) {
            event.setCancelled(true);
        }
    }
}
