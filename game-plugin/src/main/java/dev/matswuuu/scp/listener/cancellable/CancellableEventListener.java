package dev.matswuuu.scp.listener.cancellable;

import com.destroystokyo.paper.event.block.BeaconEffectEvent;
import com.destroystokyo.paper.event.entity.*;
import com.destroystokyo.paper.event.player.*;
import com.destroystokyo.paper.loottable.LootableInventoryReplenishEvent;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.damage.DamageService;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import net.diamondden.api.event.PlayerFertilizePlantEvent;
import net.diamondden.api.event.PlayerSaveEvent;
import org.bukkit.GameMode;
import org.bukkit.craftbukkit.v1_12_R1.block.CraftBlockEntityState;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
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

public class CancellableEventListener implements GameLifecycle {

    private static final double FALL_DAMAGE_MULTIPLIER = 1.5;
    private static final Set<EntityDamageEvent.DamageCause> ENABLED_CAUSES = EnumSet.of(
            EntityDamageEvent.DamageCause.CUSTOM,
            EntityDamageEvent.DamageCause.VOID,
            EntityDamageEvent.DamageCause.SUFFOCATION,

            EntityDamageEvent.DamageCause.FALL,
            EntityDamageEvent.DamageCause.ENTITY_ATTACK
    );

    @Override
    public void preinitialize(GameSCPArena arena) {
        var context = arena.getContext();
        context.cancel(EndermanAttackPlayerEvent.class);
        context.cancel(EndermanEscapeEvent.class);
        context.cancel(EntityPathfindEvent.class);
        context.cancel(EntityTeleportEndGatewayEvent.class);
        context.cancel(EntityZapEvent.class);
        context.cancel(ExperienceOrbMergeEvent.class);
        context.cancel(ProjectileCollideEvent.class);
        context.cancel(WitchConsumePotionEvent.class);
        context.cancel(WitchReadyPotionEvent.class);
        context.cancel(WitchThrowPotionEvent.class);
        context.cancel(CreeperPowerEvent.class);
        context.cancel(EnderDragonChangePhaseEvent.class);
        context.cancel(EntityAirChangeEvent.class);
        context.cancel(EntityBreakDoorEvent.class);
        context.cancel(EntityBreedEvent.class);
        context.cancel(EntityChangeBlockEvent.class);
        context.cancel(EntityCombustByBlockEvent.class);
        context.cancel(EntityCombustByEntityEvent.class);
        context.cancel(EntityCombustEvent.class);
        context.cancel(EntityCreatePortalEvent.class);
        context.cancel(EntityExplodeEvent.class);
        context.cancel(EntityInteractEvent.class);
        context.cancel(EntityPortalEvent.class);
        context.cancel(EntityPortalExitEvent.class);
        context.cancel(EntityRegainHealthEvent.class);
        context.cancel(EntityResurrectEvent.class);
        context.cancel(EntityShootBowEvent.class);
        context.cancel(EntityTameEvent.class);
        context.cancel(EntityTargetEvent.class);
        context.cancel(EntityTargetLivingEntityEvent.class);
        context.cancel(EntityTeleportEvent.class);
        context.cancel(EntityToggleGlideEvent.class);
        context.cancel(ExpBottleEvent.class);
        context.cancel(ExplosionPrimeEvent.class);
        context.cancel(FireworkExplodeEvent.class);
        context.cancel(FoodLevelChangeEvent.class);
        context.cancel(LingeringPotionSplashEvent.class);
        context.cancel(PigZapEvent.class);
        context.cancel(PotionSplashEvent.class);
        context.cancel(ProjectileHitEvent.class);
        context.cancel(ProjectileLaunchEvent.class);
        context.cancel(SheepDyeWoolEvent.class);
        context.cancel(SheepRegrowWoolEvent.class);
        context.cancel(SlimeSplitEvent.class);
        context.cancel(SpawnerSpawnEvent.class);
        context.cancel(VillagerAcquireTradeEvent.class);
        context.cancel(VillagerReplenishTradeEvent.class);
        context.cancel(PlayerUnleashEntityEvent.class);
        context.cancel(EntityDismountEvent.class);
        context.cancel(EntityMountEvent.class);
        context.cancel(HangingBreakByEntityEvent.class);
        context.cancel(HangingBreakEvent.class);
        context.cancel(HangingPlaceEvent.class);
        context.cancel(BeaconEffectEvent.class);
        context.cancel(BlockBurnEvent.class);
        context.cancel(BlockDamageEvent.class);
        context.cancel(BlockDispenseEvent.class);
        context.cancel(BlockExplodeEvent.class);
        context.cancel(BlockFadeEvent.class);
        context.cancel(BlockFormEvent.class);
        context.cancel(BlockFromToEvent.class);
        context.cancel(BlockGrowEvent.class);
        context.cancel(BlockIgniteEvent.class);
        context.cancel(BlockMultiPlaceEvent.class);
        context.cancel(BlockPhysicsEvent.class);
        context.cancel(BlockPistonExtendEvent.class);
        context.cancel(BlockPistonRetractEvent.class);
        context.cancel(BlockSpreadEvent.class);
        context.cancel(CauldronLevelChangeEvent.class);
        context.cancel(EntityBlockFormEvent.class);
        context.cancel(LeavesDecayEvent.class);
        context.cancel(NotePlayEvent.class);
        context.cancel(SignChangeEvent.class);
        context.cancel(BrewEvent.class);
        context.cancel(BrewingStandFuelEvent.class);
        context.cancel(FurnaceBurnEvent.class);
        context.cancel(FurnaceSmeltEvent.class);

        context.filter(PlayerAdvancementCriterionGrantEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerPickupExperienceEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerReadyArrowEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerTeleportEndGatewayEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(LootableInventoryReplenishEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerFertilizePlantEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerSaveEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerArmorStandManipulateEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerBedEnterEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerBucketEmptyEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerBucketFillEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerEditBookEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerFishEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerItemConsumeEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerItemDamageEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerItemMendEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerPickupArrowEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerPortalEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerShearEntityEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerSwapHandItemsEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PlayerStatisticIncrementEvent.class, EventPriority.MONITOR,
                e -> e.getPlayer().getGameMode() == GameMode.CREATIVE);

        context.filter(CraftItemEvent.class,
                e -> e.getView().getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(EnchantItemEvent.class,
                e -> e.getView().getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(InventoryOpenEvent.class,
                e -> e.getView().getPlayer().getGameMode() == GameMode.CREATIVE);
        context.filter(PrepareItemEnchantEvent.class,
                e -> e.getView().getPlayer().getGameMode() == GameMode.CREATIVE);

        context.filter(InventoryClickEvent.class,
                e -> e.getView().getPlayer().getGameMode() == GameMode.CREATIVE
                        || (e.getSlot() != 40 && (e.getSlot() != 39 || !usesPlayerHead(e.getView().getPlayer()))));

        context.subscribe(EntityDamageEvent.class, this::on);
        context.subscribe(PlayerInteractEvent.class, this::on);
        context.subscribe(InventoryDragEvent.class, this::onInventoryDrag);
    }

    private boolean usesPlayerHead(HumanEntity entity) {
        if (!(entity instanceof Player player)) return false;
        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        return scpPlayer != null && scpPlayer.getRole() != null && scpPlayer.getRole().isUsePlayerHead();
    }

    public void onInventoryDrag(InventoryDragEvent event) {
        var player = event.getView().getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) return;
        if (!usesPlayerHead(player)) return;
        if (event.getRawSlots().stream().anyMatch(raw -> event.getView().convertSlot(raw) == 39)) {
            event.setCancelled(true);
        }
    }

    public void on(EntityDamageEvent event) {
        if (event.isCancelled()) return;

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
