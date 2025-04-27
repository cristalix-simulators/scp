package dev.matswuuu.scp.lobby.plugin.listener.cancellable;

import com.destroystokyo.paper.event.block.BeaconEffectEvent;
import com.destroystokyo.paper.event.entity.*;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.event.listener.EventListener;
import net.diamondden.api.AsyncPreLoginEvent;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.BrewingStandFuelEvent;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.player.*;
import org.spigotmc.event.entity.EntityDismountEvent;
import org.spigotmc.event.entity.EntityMountEvent;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CancellableEventListener<T extends Event & Cancellable>
        implements BukkitEventListener<T> {

    private static final Set<Class<?>> CANCELLABLE_EVENTS = Set.of(
            // Entity
            EndermanAttackPlayerEvent.class,
            EndermanEscapeEvent.class,
            EntityKnockbackByEntityEvent.class,
            EntityPathfindEvent.class,
            EntityTeleportEndGatewayEvent.class,
            EntityZapEvent.class,
            ExperienceOrbMergeEvent.class,
            ProjectileCollideEvent.class,
            WitchConsumePotionEvent.class,
            WitchReadyPotionEvent.class,
            WitchThrowPotionEvent.class,
            CreeperPowerEvent.class,
            EnderDragonChangePhaseEvent.class,
            EntityAirChangeEvent.class,
            EntityBreakDoorEvent.class,
            EntityBreedEvent.class,
            EntityChangeBlockEvent.class,
            EntityCombustByBlockEvent.class,
            EntityCombustByEntityEvent.class,
            EntityCombustEvent.class,
            EntityCreatePortalEvent.class,
            EntityExplodeEvent.class,
            EntityInteractEvent.class,
            EntityPickupItemEvent.class,
            EntityPortalEvent.class,
            EntityPortalExitEvent.class,
            EntityRegainHealthEvent.class,
            EntityResurrectEvent.class,
            EntityShootBowEvent.class,
            EntityTameEvent.class,
            EntityTargetEvent.class,
            EntityTargetLivingEntityEvent.class,
            EntityTeleportEvent.class,
            EntityToggleGlideEvent.class,
            ExpBottleEvent.class,
            ExplosionPrimeEvent.class,
            FireworkExplodeEvent.class,
            FoodLevelChangeEvent.class,
            HorseJumpEvent.class,
            LingeringPotionSplashEvent.class,
            PigZapEvent.class,
            PotionSplashEvent.class,
            ProjectileHitEvent.class,
            ProjectileLaunchEvent.class,
            SheepDyeWoolEvent.class,
            SheepRegrowWoolEvent.class,
            SlimeSplitEvent.class,
            SpawnerSpawnEvent.class,
            VillagerAcquireTradeEvent.class,
            VillagerReplenishTradeEvent.class,
            PlayerUnleashEntityEvent.class,
            EntityDismountEvent.class,
            EntityMountEvent.class,

            // Hanging
            HangingBreakByEntityEvent.class,
            HangingBreakEvent.class,
            HangingPlaceEvent.class,

            // Block
            BeaconEffectEvent.class,
            BlockBreakEvent.class,
            BlockBurnEvent.class,
            BlockDamageEvent.class,
            BlockDispenseEvent.class,
            BlockExplodeEvent.class,
            BlockFadeEvent.class,
            BlockFormEvent.class,
            BlockFromToEvent.class,
            BlockGrowEvent.class,
            BlockIgniteEvent.class,
            BlockMultiPlaceEvent.class,
            BlockPhysicsEvent.class,
            BlockPistonEvent.class,
            BlockPistonExtendEvent.class,
            BlockPistonRetractEvent.class,
            BlockPlaceEvent.class,
            BlockSpreadEvent.class,
            CauldronLevelChangeEvent.class,
            EntityBlockFormEvent.class,
            LeavesDecayEvent.class,
            NotePlayEvent.class,
            SignChangeEvent.class,
            BrewEvent.class,
            BrewingStandFuelEvent.class,
            FurnaceBurnEvent.class,
            FurnaceSmeltEvent.class
    );

    @Override
    public void onEvent(T event) {
        var cancelled = CANCELLABLE_EVENTS.contains(event.getClass());
        if (cancelled) {  // Set only if cancelled
            event.setCancelled(true);
        }
    }

}
