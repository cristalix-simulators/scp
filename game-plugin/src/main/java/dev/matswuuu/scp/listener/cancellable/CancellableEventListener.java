package dev.matswuuu.scp.listener.cancellable;

import com.destroystokyo.paper.event.block.BeaconEffectEvent;
import com.destroystokyo.paper.event.entity.*;
import com.destroystokyo.paper.event.player.*;
import com.destroystokyo.paper.loottable.LootableInventoryReplenishEvent;
import dev.matswuuu.scp.damage.DamageService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import net.diamondden.api.event.PlayerFertilizePlantEvent;
import net.diamondden.api.event.PlayerSaveEvent;
import org.bukkit.GameMode;
import org.bukkit.craftbukkit.v1_12_R1.block.CraftBlockEntityState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.material.Openable;
import org.bukkit.material.Redstone;
import org.spigotmc.event.entity.EntityDismountEvent;
import org.spigotmc.event.entity.EntityMountEvent;

import java.util.EnumSet;
import java.util.Set;

public class CancellableEventListener implements Listener {

    private static final double FALL_DAMAGE_MULTIPLIER = 1.5;
    private static final Set<EntityDamageEvent.DamageCause> ENABLED_CAUSES = EnumSet.of(
            EntityDamageEvent.DamageCause.CUSTOM,
            EntityDamageEvent.DamageCause.VOID,
            EntityDamageEvent.DamageCause.SUFFOCATION,

            EntityDamageEvent.DamageCause.FALL,
            EntityDamageEvent.DamageCause.ENTITY_ATTACK
    );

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
    public void on(EntityCombustByBlockEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityCombustByEntityEvent event) {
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
    public void on(EntityTargetLivingEntityEvent event) {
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
    public void on(HorseJumpEvent event) {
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
    public void on(HangingBreakByEntityEvent event) {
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
    public void on(BlockPistonEvent event) {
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
    public void on(BlockSpreadEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(CauldronLevelChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void on(EntityBlockFormEvent event) {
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
    public void on(PlayerArmorStandManipulateEvent event) {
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
    public void on(PlayerSwapHandItemsEvent event) {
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
    public void on(CraftItemEvent event) {
        if (event.getView().getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void on(EnchantItemEvent event) {
        if (event.getView().getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void on(InventoryOpenEvent event) {
        if (event.getView().getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void on(PrepareItemEnchantEvent event) {
        if (event.getView().getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void on(InventoryClickEvent event) {
        if (event.getView().getPlayer().getGameMode() != GameMode.CREATIVE && event.getSlot() == 40) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void on(EntityDamageEvent event) {
        var cause = event.getCause();
        var cancelled = !ENABLED_CAUSES.contains(cause);
        if (cancelled) {  // Set only if cancelled
            event.setCancelled(true);
            return;
        }

        var target = event.getEntity();

        switch (cause) {
            case SUFFOCATION -> {
                if (target instanceof Player targetPlayer) {
                    var targetScpPlayer = targetPlayer.<SCPSessionPlayer>getBungeePlayer();
                    if (targetScpPlayer.getRole().getName().equals("scp-106")) {
                        event.setCancelled(true);
                    }
                }
            }
            case FALL -> {
                if (target instanceof Player targetPlayer) {
                    var targetScpPlayer = targetPlayer.<SCPSessionPlayer>getBungeePlayer();
                    if (!DamageService.canDamage(targetScpPlayer, null)) {
                        event.setCancelled(true);
                        return;
                    }
                }

                event.setDamage(event.getDamage() * FALL_DAMAGE_MULTIPLIER);
            }
            case ENTITY_ATTACK -> {
                if (event instanceof EntityDamageByEntityEvent damageByEntityEvent) {
                    var damager = damageByEntityEvent.getDamager();

                    if (target instanceof Player targetPlayer && damager instanceof Player damagerPlayer) {
                        var targetScpPlayer = targetPlayer.<SCPSessionPlayer>getBungeePlayer();
                        var damageScpPlayer = damagerPlayer.<SCPSessionPlayer>getBungeePlayer();

                        if (!DamageService.canDamage(targetScpPlayer, damageScpPlayer)) {
                            event.setCancelled(true);
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void on(PlayerInteractEvent event) {
        var player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) return;

        var block = event.getClickedBlock();
        if (block == null) return;

        var blockState = block.getState();
        if (blockState instanceof CraftBlockEntityState<?>) {
            event.setCancelled(true);
            return;
        }

        switch (blockState.getData()) {
            case Redstone _, Openable _ -> event.setCancelled(true);
            default -> {}
        }
    }

}
