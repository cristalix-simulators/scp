package dev.matswuuu.scp.role.scp;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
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
import ru.cristalix.core.math.V3;
import ru.cristalix.core.multiarena.IArena;
import ru.cristalix.core.multiarena.IArenaController;
import ru.cristalix.core.tinyprotocol.PacketEvent;
import ru.cristalix.core.tinyprotocol.ProtocolInjector;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SCP106Manager implements GameLifecycle {

    private static final String SCP_106 = "scp-106";
    private static final String LAST_ZONE_KEY = "last-zone";
    private static final Duration ATTACK_SPEED = Duration.ofSeconds(5);
    private static final int DAMAGE = 5;
    private static final double ESCAPE_PLACES = 0.375;

    Map<UUID, GameSCPArena> players = new HashMap<>();
    Multimap<SCPSessionPlayer, SCPSessionPlayer> playersInDimension = HashMultimap.create();
    DamageService damageService;
    Plugin plugin;
    DoorService doorService;

    public SCP106Manager(DamageService damageService,
                         Plugin plugin,
                         DoorService doorService) {
        this.damageService = damageService;
        this.plugin = plugin;
        this.doorService = doorService;

        ProtocolInjector.getInstance().register(PacketPlayOutBlockChange.class, this::onPacketBlockChange, 0);
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.every(20, _ -> damage());
        context.subscribe(EntityDamageByEntityEvent.class, EventPriority.LOWEST, this::onEntityDamageByEntity);
        context.subscribe(PlayerDeathEvent.class, EventPriority.LOWEST, this::onPlayerDeath);
        context.subscribe(PlayerTeleportEvent.class, this::onPlayerTeleport);
        context.subscribe(PlayerAttemptTeleportEvent.class, this::onPlayerAttemptTeleport);
        context.subscribe(PlayerUseHealingItemEvent.class, this::onPlayerUseHealingItem);
    }

    public void damage() {
        playersInDimension.entries().removeIf(e -> {
            var scpPlayer = e.getValue();
            var player = scpPlayer.getPlayer();
            if (player == null) return true;

            if (player.getHealth() - DAMAGE <= 1) {
                damageService.damage(player, null, DAMAGE, false);
                return true;
            }

            damageService.damage(player, null, DAMAGE, false);

            var arena = players.get(e.getKey().getId());
            var structure = getDimensionStructure(arena);
            if (structure == null) return false;

            var escapePoints = structure.getAllEscapeLocations();
            if (escapePoints.isEmpty()) return false;

            var playerLocation = player.getLocation();
            var nearEscape = escapePoints.stream()
                    .anyMatch(location -> location.distanceSquared(playerLocation) <= 9);
            if (!nearEscape) return false;

            var safePlaces = (int) (escapePoints.size() * ESCAPE_PLACES);
            var escaped = org.apache.commons.lang3.RandomUtils.nextInt(0, escapePoints.size()) <= safePlaces;

            var scp106 = e.getKey();
            var scp106Arena = players.get(scp106.getId());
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

    @Override
    public void initialize(GameSCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getSCPPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (!playerRole.equals(SCP_106)) continue;

            var player = scpPlayer.getPlayer();
            player.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(1);
            PlayerUtil.getEntity(player).checkMove = false;
            players.put(scpPlayer.getId(), arena);
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        for (var scpPlayer : arena.getSCPPlayers()) {
            players.remove(scpPlayer.getId());
            playersInDimension.removeAll(scpPlayer);
        }
    }

    private void moveToDimension(SCPSessionPlayer scp106, SCPSessionPlayer scpPlayer) {
        playersInDimension.put(scp106, scpPlayer);

        var arena = players.get(scp106.getId());
        var player = scpPlayer.getPlayer();

        var playerLocation = player.getLocation();
        var playerV3 = new V3(playerLocation.getX(), playerLocation.getY(), playerLocation.getZ());
        var zone = arena.getMap().getZones().entrySet().stream()
                .filter(e -> e.getKey().startsWith("zone-"))
                .filter(e -> e.getValue().contains(playerV3))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Zone for player %s not found".formatted(player.getUniqueId())));
        NBTUtils.setString(player, LAST_ZONE_KEY, zone);

        GameUtil.hidePlayers(plugin, arena, player);
        var structure = getDimensionStructure(arena);
        if (structure == null) return;
        player.teleport(structure.getSpawnLocation());
    }

    private void moveOutFromDimension(SCPSessionPlayer scp106, SCPSessionPlayer scpPlayer) {
        var stateMap = scpPlayer.getStateMap();
        stateMap.put(PlayerState.SCP_106_INJURY, Long.MAX_VALUE);
        stateMap.remove(PlayerState.SCP_106_CORROSION);

        var player = scpPlayer.getPlayer();
        var lastZone = NBTUtils.getString(player, LAST_ZONE_KEY);
        var arena = players.get(scp106.getId());
        var structure = getDimensionStructure(arena);
        if (structure == null) return;

        var locations = structure.getEscapeLocations(lastZone);
        if (locations.isEmpty()) {
            plugin.getLogger().warning("No escape locations for zone " + lastZone);
            return;
        }
        var location = CollectionRandomUtils.getRandomElement(locations);
        player.teleport(location);

        new ModTransfer()
                .send(SCPChannel.REMOVE_CORROSION, player);

        NBTUtils.removeKey(player, LAST_ZONE_KEY);
        GameUtil.glow(scp106.getPlayer(), player, Long.MAX_VALUE);
    }

    private void onPacketBlockChange(PacketEvent<PacketPlayOutBlockChange> event) {
        var player = event.getPlayer();
        if (!players.containsKey(player.getUniqueId())) return;

        var packet = event.getPacket();
        var blockPosition = BlockPosition.fromLong(packet.positionKey);
        var block = player.getWorld().getBlockAt(blockPosition.getX(), blockPosition.getY(), blockPosition.getZ());

        if (doorService.isDoorBlock(block)) {
            packet.block = Block.getByCombinedId(0);
        }
    }

    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damagerPlayer)) return;
        if (!players.containsKey(damagerPlayer.getUniqueId())) return;

        if (!(event.getEntity() instanceof Player targetPlayer)) return;
        if (NBTUtils.hasKey(targetPlayer, LAST_ZONE_KEY)) return; // Prevent StackOverflowException

        var target = targetPlayer.<SCPSessionPlayer>getBungeePlayer();
        if (!GameUtil.isHuman(target)) return;

        var damager = damagerPlayer.<SCPSessionPlayer>getBungeePlayer();
        var id = "attack";
        if (CooldownUtils.hasCooldown(damager.getPlayer().getName(), id)) {
            event.setCancelled(true);
        } else {
            CooldownUtils.setCooldown(damager.getPlayer().getName(), id, ATTACK_SPEED.toMillis(), TimeUnit.MILLISECONDS);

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
                event.setDamage(10_000);
                return;
            }

            stateMap.put(PlayerState.SCP_106_CORROSION, Long.MAX_VALUE);
            new ModTransfer()
                    .send(SCPChannel.ADD_CORROSION, target.getPlayer());
        }
    }

    private void removePlayer(SCPSessionPlayer scpPlayer) {
        playersInDimension.entries().removeIf(e -> {
            if (!(e.getValue().getPlayer().equals(scpPlayer))) return false;
            var arena = players.get(e.getKey().getId());

            var player = scpPlayer.getPlayer();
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

        if (NBTUtils.hasKey(player, LAST_ZONE_KEY)) {
            event.getDrops().clear();
            removePlayer(scpPlayer);
        }
    }

    public void onPlayerTeleport(PlayerTeleportEvent event) {
        var scpPlayer = event.getPlayer().<SCPSessionPlayer>getBungeePlayer();

        var entry = List.copyOf(playersInDimension.entries()).stream()
                .filter(e -> e.getValue().equals(scpPlayer))
                .findFirst()
                .orElse(null);
        if (entry == null) return;

        var arena = players.get(entry.getKey().getId());
        var structure = getDimensionStructure(arena);
        if (structure == null) return;

        if (structure.contains(event.getFrom())) {
            removePlayer(scpPlayer);
        }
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
                    plugin.getLogger().warning("SCP-106 dimension structure is missing on map " + gameMap.getData().getPath());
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
            new ModTransfer()
                    .send(SCPChannel.REMOVE_CORROSION, scpPlayer.getPlayer());
        }
    }

}
