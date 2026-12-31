package dev.matswuuu.scp.role.scp.scp106;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.map.door.DoorService;
import dev.matswuuu.scp.map.structure.SCP106DimensionStructure;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.*;
import dev.matswuuu.scp.damage.DamageService;
import dev.matswuuu.scp.item.event.item.PlayerAttemptTeleportEvent;
import dev.matswuuu.scp.item.event.item.healing.PlayerUseHealingItemEvent;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPPlayer;
import gg.cristalix.wada.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.event.EventContext;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.tinyprotocol.PacketEvent;
import ru.cristalix.core.tinyprotocol.ProtocolInjector;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SCP106Manager implements PlayerGameLifecycle {

    private static final String SCP_106 = "scp-106";
    private static final String LAST_ZONE_KEY = "last-zone";

    Multimap<SCPSessionPlayer, SCPSessionPlayer> playersInDimension = HashMultimap.create();
    // Origin zone per victim, kept server-side: entity NBT (LAST_ZONE_KEY) lives on the
    // Bukkit entity and is lost when it is recreated on rejoin, so the escape teleport
    // would resolve to an empty zone and strand/send the player to the wrong world.
    Map<UUID, String> lastZoneByPlayer = new HashMap<>();
    DamageService damageService;
    Plugin plugin;
    DoorService doorService;
    ConfigSupplier<SCP106Properties> scp106Config;

    public SCP106Manager(DamageService damageService,
                         Plugin plugin,
                         DoorService doorService,
                         ConfigSupplier<SCP106Properties> scp106Config) {
        this.damageService = damageService;
        this.plugin = plugin;
        this.doorService = doorService;
        this.scp106Config = scp106Config;

        ProtocolInjector.getInstance().register(PacketPlayOutBlockChange.class, this::onPacketBlockChange, 0);
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.subscribe(EntityDamageByEntityEvent.class, EventPriority.LOWEST, this::onEntityDamageByEntity);
        context.subscribe(PlayerDeathEvent.class, EventPriority.LOWEST, this::onPlayerDeath);
        context.subscribe(PlayerTeleportEvent.class, this::onPlayerTeleport);
        context.subscribe(PlayerAttemptTeleportEvent.class, this::onPlayerAttemptTeleport);
        context.subscribe(PlayerUseHealingItemEvent.class, this::onPlayerUseHealingItem);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        arena.getSCPPlayers().stream()
                .filter(scpPlayer -> scpPlayer.getRole().getName().equals(SCP_106))
                .forEach(scpPlayer -> {
                    var player = scpPlayer.getPlayer();
                    player.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(1);
                    PlayerUtil.getEntity(player).checkMove = false;
                });
        arena.getContext().every(scp106Config.get().getUpdateIntervalTicks(), _ -> damage());
    }

    @Override
    public void stop(GameSCPArena arena) {
        for (var scpPlayer : arena.getSCPPlayers()) {
            playersInDimension.removeAll(scpPlayer);
            lastZoneByPlayer.remove(scpPlayer.getId());
        }
    }

    @Override
    public void onPlayerJoin(SCPSessionPlayer scpPlayer, GameSCPArena arena) {
        // The Bukkit entity is recreated on rejoin, losing the LAST_ZONE_KEY NBT.
        // DisconnectNpcService teleports the player back to the saved pocket-dimension
        // location, so restore the entity state here; without it the escape teleport
        // resolves to an empty zone and the player ends up in the wrong world.
        var lastZone = lastZoneByPlayer.get(scpPlayer.getId());
        if (lastZone == null) return;
        var stillInside = playersInDimension.values().stream()
                .anyMatch(victim -> victim.getId().equals(scpPlayer.getId()));
        if (!stillInside) {
            lastZoneByPlayer.remove(scpPlayer.getId());
            return;
        }

        var player = scpPlayer.getPlayer();
        if (player == null) return;

        NBTUtils.setString(player, LAST_ZONE_KEY, lastZone);
        GameUtil.hidePlayers(plugin, arena, player);
    }

    public void damage() {
        var config = scp106Config.get();
        playersInDimension.entries().removeIf(e -> {
            var scpPlayer = e.getValue();
            var player = scpPlayer.getPlayer();
            // Keep offline players tracked: DisconnectNpcService teleports them back to
            // the saved dimension location on rejoin and onPlayerJoin restores the NBT.
            // Dropping them here used to leave them physically in the pocket dimension
            // but logically outside of it (or vice versa) after rejoin.
            if (player == null) return false;

            if (player.getHealth() - config.getDamage() <= config.getMinHealthThreshold()) {
                damageService.damage(player, null, config.getDamage(), false);
                cleanupDimensionState(e.getKey().getArena(), scpPlayer);
                return true;
            }

            damageService.damage(player, null, config.getDamage(), false);

            var arena = e.getKey().getArena();
            var structure = getDimensionStructure(arena);
            if (structure == null) return false;

            var escapePoints = structure.getAllPortalInputLocations();
            if (escapePoints.isEmpty()) return false;

            var playerLocation = player.getLocation();
            var escapeRadiusSquared = config.getEscapeRadius() * config.getEscapeRadius();
            var nearEscape = escapePoints.stream()
                    .anyMatch(location -> location.distanceSquared(playerLocation) <= escapeRadiusSquared);
            if (!nearEscape) return false;

            var safePlaces = (int) (escapePoints.size() * config.getEscapePlaces());
            var escaped = org.apache.commons.lang3.RandomUtils.nextInt(0, escapePoints.size()) < safePlaces;

            var scp106 = e.getKey();
            var scp106Arena = scp106.getArena();
            scp106Arena.getContext().after(_ -> {
                GameUtil.showPlayers(plugin, scp106Arena, player);

                if (escaped) {
                    moveOutFromDimension(scp106, scpPlayer);
                } else {
                    damageService.damage(player, scp106.getPlayer(), Float.MAX_VALUE, false);
                }
            });

            return true;
        });
    }

    private void moveToDimension(SCPSessionPlayer scp106, SCPSessionPlayer scpPlayer) {
        var arena = scp106.getArena();
        var structure = getDimensionStructure(arena);
        if (structure == null) return;

        var spawn = structure.getSpawnLocation();
        if (spawn == null) {
            log.warn("SCP-106 dimension spawn is missing on map {}", arena.getGameMap().getData().getPath());
            return;
        }

        var player = scpPlayer.getPlayer();
        var zone = getZone(arena, player.getLocation());
        if (zone == null) {
            log.warn("Zone for player {} not found", player.getUniqueId());
            return;
        }

        NBTUtils.setString(player, LAST_ZONE_KEY, zone);
        lastZoneByPlayer.put(scpPlayer.getId(), zone);
        playersInDimension.put(scp106, scpPlayer);
        GameUtil.hidePlayers(plugin, arena, player);
        player.teleport(spawn);
    }

    private String getZone(GameSCPArena arena, Location location) {
        var playerVector = location.toVector();
        return arena.getGameMap().getStructures().stream()
                .filter(structure -> playerVector.isInAABB(structure.getMinLoc().toVector(), structure.getMaxLoc().toVector()))
                .map(structure -> "zone-" + structure.getScheme().getZone())
                .findFirst()
                .orElse(null);
    }

    private void moveOutFromDimension(SCPSessionPlayer scp106, SCPSessionPlayer scpPlayer) {
        var stateMap = scpPlayer.getStateMap();
        stateMap.put(PlayerState.SCP_106_INJURY, Long.MAX_VALUE);
        stateMap.remove(PlayerState.SCP_106_CORROSION);

        var player = scpPlayer.getPlayer();
        if (player == null) return;
        var lastZone = NBTUtils.getString(player, LAST_ZONE_KEY);
        if (lastZone == null || lastZone.isEmpty()) {
            // Entity NBT is lost on rejoin; fall back to the server-side record.
            lastZone = lastZoneByPlayer.get(scpPlayer.getId());
        }
        if (lastZone == null || lastZone.isEmpty()) {
            log.warn("No saved zone for player {}, cannot move out from dimension", scpPlayer.getId());
            return;
        }
        var arena = scp106.getArena();
        var structure = getDimensionStructure(arena);
        if (structure == null) return;

        var locations = structure.getEscapeLocations(arena.getGameMap(), lastZone);
        if (locations.isEmpty()) {
            log.warn("No escape locations for zone {}", lastZone);
            return;
        }
        var location = CollectionRandomUtils.getRandomElement(locations);
        // Guard against cross-world teleports: never send the player to a location
        // in a different world than the one they are currently in.
        if (location.getWorld() == null || player.getWorld() == null
                || !location.getWorld().equals(player.getWorld())) {
            log.warn("Refusing cross-world escape teleport for player {}", scpPlayer.getId());
            return;
        }
        player.teleport(location);

        new ModTransfer()
                .send(SCPChannel.REMOVE_CORROSION, player);

        NBTUtils.removeKey(player, LAST_ZONE_KEY);
        lastZoneByPlayer.remove(scpPlayer.getId());
        var scp106Player = scp106.getPlayer();
        if (scp106Player != null) {
            GameUtil.glow(scp106Player, player, Long.MAX_VALUE);
        }
    }

    private void cleanupDimensionState(GameSCPArena arena, SCPSessionPlayer scpPlayer) {
        lastZoneByPlayer.remove(scpPlayer.getId());
        var player = scpPlayer.getPlayer();
        if (player == null) return;
        if (NBTUtils.hasKey(player, LAST_ZONE_KEY)) {
            NBTUtils.removeKey(player, LAST_ZONE_KEY);
        }
        GameUtil.showPlayers(plugin, arena, player);
    }

    private void onPacketBlockChange(PacketEvent<PacketPlayOutBlockChange> event) {
        var player = event.getPlayer();
        var bungeePlayer = player.getBungeePlayer();
        if (!(bungeePlayer instanceof SCPSessionPlayer scpPlayer)) return;
        if (!scpPlayer.getRole().getName().equals(SCP_106)) return;

        var packet = event.getPacket();
        var blockPosition = BlockPosition.fromLong(packet.positionKey);
        var block = player.getWorld().getBlockAt(blockPosition.getX(), blockPosition.getY(), blockPosition.getZ());

        if (doorService.isDoorBlock(block)) {
            packet.block = Block.getByCombinedId(0);
        }
    }

    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damagerPlayer)) return;
        var damager = damagerPlayer.<SCPSessionPlayer>getBungeePlayer();
        if (!damager.getRole().getName().equals(SCP_106)) return;

        if (!(event.getEntity() instanceof Player targetPlayer)) return;
        if (NBTUtils.hasKey(targetPlayer, LAST_ZONE_KEY)) return; // Prevent StackOverflowException

        var target = targetPlayer.<SCPSessionPlayer>getBungeePlayer();
        if (!GameUtil.isHuman(target)) return;

        var id = "attack";
        if (CooldownUtils.hasCooldown(damager.getPlayer().getName(), id)) {
            event.setCancelled(true);
        } else {
            CooldownUtils.setCooldown(damager.getPlayer().getName(), id, scp106Config.get().getAttackSpeed().toMillis(), TimeUnit.MILLISECONDS);

            var stateMap = target.getStateMap();
            if (stateMap.containsKey(PlayerState.SCP_207)) {
                stateMap.remove(PlayerState.SCP_207);
                return;
            }

            if (stateMap.containsKey(PlayerState.SCP_106_CORROSION)) {
                moveToDimension(damager, target);
                return;
            }

            if (stateMap.containsKey(PlayerState.SCP_106_INJURY)) {
                event.setDamage(scp106Config.get().getFatalDamage());
                return;
            }

            stateMap.put(PlayerState.SCP_106_CORROSION, Long.MAX_VALUE);
            new ModTransfer()
                    .send(SCPChannel.ADD_CORROSION, target.getPlayer());
        }
    }

    private void removePlayer(SCPSessionPlayer scpPlayer) {
        lastZoneByPlayer.remove(scpPlayer.getId());
        playersInDimension.entries().removeIf(e -> {
            if (!e.getValue().getId().equals(scpPlayer.getId())) return false;
            var arena = e.getKey().getArena();

            var player = scpPlayer.getPlayer();
            if (player == null) return true;

            GameUtil.showPlayers(plugin, arena, player);
            NBTUtils.removeKey(player, LAST_ZONE_KEY);
            return true;
        });
    }

    public void onPlayerDeath(PlayerDeathEvent event) {
        var player = event.getEntity();

        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        var stateMap = scpPlayer.getStateMap();
        stateMap.remove(PlayerState.SCP_106_CORROSION);
        stateMap.remove(PlayerState.SCP_106_INJURY);

        if (NBTUtils.hasKey(player, LAST_ZONE_KEY) || lastZoneByPlayer.containsKey(scpPlayer.getId())) {
            event.getDrops().clear();
            // К моменту смерти запись в playersInDimension уже удалена в damage(),
            // поэтому снимаем ключ напрямую, а не только через removePlayer
            NBTUtils.removeKey(player, LAST_ZONE_KEY);
            lastZoneByPlayer.remove(scpPlayer.getId());
            removePlayer(scpPlayer);
        }
    }

    public void onPlayerTeleport(PlayerTeleportEvent event) {
        var scpPlayer = event.getPlayer().<SCPSessionPlayer>getBungeePlayer();
        List.copyOf(playersInDimension.entries()).stream()
                .filter(e -> e.getValue().equals(scpPlayer))
                .findFirst()
                .ifPresent(entry -> {
                    var arena = entry.getKey().getArena();
                    var structure = getDimensionStructure(arena);
                    if (structure == null) return;

                    if (structure.contains(event.getFrom())) {
                        removePlayer(scpPlayer);
                    }
                });
    }

    public void onPlayerAttemptTeleport(PlayerAttemptTeleportEvent event) {
        Player player = event.getPlayer();
        SCPSessionPlayer scpPlayer = player.getBungeePlayer();
        GameSCPArena arena = scpPlayer.getArena();
        var structure = getDimensionStructure(arena);
        if (structure == null) return;

        if (structure.contains(event.getTo())) {
            event.setCancelled(true);
        }
    }

    private SCP106DimensionStructure getDimensionStructure(GameSCPArena arena) {
        if (arena == null) return null;
        var gameMap = arena.getGameMap();
        if (gameMap == null) return null;
        return gameMap.getStructures(SCP106DimensionStructure.class).stream()
                .findFirst()
                .orElseGet(() -> {
                    log.warn("SCP-106 dimension structure is missing on map {}", gameMap.getData().getPath());
                    return null;
                });
    }

    public void onPlayerUseHealingItem(PlayerUseHealingItemEvent event) {
        var scpPlayer = event.getPlayer().<SCPSessionPlayer>getBungeePlayer();
        if (!scpPlayer.getStateMap().containsKey(PlayerState.SCP_106_CORROSION)) return;

        var itemName = event.getItemName();
        if (itemName.equals("adrenaline-syringe")) {
            event.setInstantStaminaRegeneration(SCPPlayer.MAX_STAMINA);
        } else if (itemName.equals("scp-500")) {
            scpPlayer.getStateMap().remove(PlayerState.SCP_106_CORROSION);
            new ModTransfer()
                    .send(SCPChannel.REMOVE_CORROSION, scpPlayer.getPlayer());
        }
    }

}
