package dev.matswuuu.scp.game.role.scp;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.map.door.DoorService;
import dev.matswuuu.scp.plugin.map.structure.door.DoorState;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.item.event.item.PlayerAttemptTeleportEvent;
import dev.matswuuu.scp.plugin.item.event.item.healing.PlayerUseHealingItemEvent;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.utils.collection.CollectionUtils;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.game.world.data.GameWorld;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.*;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.core.math.V3;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP106Manager implements GameLifecycle {

    private static final String SCP_106 = "scp-106";
    private static final String LAST_ZONE_KEY = "last-zone";
    private static final Duration ATTACK_SPEED = Duration.ofSeconds(5);
    private static final int DAMAGE = 5;
    private static final double ESCAPE_PLACES = 0.375;

    Map<UUID, GameSCPArena> players = new HashMap<>();
    Multimap<SCPSessionPlayer, SCPSessionPlayer> playersInDimension = HashMultimap.create();
    GameWorldService gameWorldService;
    DamageService damageService;
    SchedulerService schedulerService;
    CooldownService cooldownService;
    AbstractSpringPlugin plugin;

    @NonFinal
    GameWorld dimension;
    @NonFinal
    List<Location> escapePoints;

    @PostConstruct
    public void init() {
        dimension = gameWorldService.getGameWorld("scp106-dimension");
        // TODO: Replace with custom points instead of BuildWorldState
        escapePoints = gameWorldService.getPoints(dimension, "scp106-escape").stream()
                .map(point -> gameWorldService.getLocation(dimension.getWorld(), point))
                .toList();
    }

    @Async
    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.SECONDS)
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

            var playerLocation = player.getLocation();
            var playerWorld = player.getWorld();

            var nearEscape = false;
            for (var location : escapePoints) {
                if (!location.getWorld().equals(playerWorld)) return true;
                if (location.distanceSquared(playerLocation) <= 9) {
                    nearEscape = true;
                    break;
                }
            }

            if (!nearEscape) return false;

            var safePlaces = (int) (escapePoints.size() * ESCAPE_PLACES);
            var escaped = RandomUtils.nextInt(0, escapePoints.size()) <= safePlaces;

            var scp106 = e.getKey();
            schedulerService.runTask(() -> {
                var arena = players.get(scp106.getId());
                GameUtil.showPlayers(plugin, arena, player);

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
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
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
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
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
        var zone = arena.getGameWorld().getBuildWorldState().getZones().entrySet().stream()
                .filter(e -> e.getKey().startsWith("zone-"))
                .filter(e -> e.getValue().isInZone(playerV3))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Zone for player %s not found".formatted(player.getUniqueId())));
        NBTUtils.setString(player, LAST_ZONE_KEY, zone);

        GameUtil.hidePlayers(plugin, arena, player);
        player.teleport(dimension.getSpawnLocation());
    }

    private void moveOutFromDimension(SCPSessionPlayer scp106, SCPSessionPlayer scpPlayer) {
        var stateMap = scpPlayer.getStateMap();
        stateMap.put(PlayerState.SCP_106_INJURY, Long.MAX_VALUE);
        stateMap.remove(PlayerState.SCP_106_CORROSION);

        var player = scpPlayer.getPlayer();
        var lastZone = NBTUtils.getString(player, LAST_ZONE_KEY);
        var gameWorld = players.get(scp106.getId()).getGameWorld();
        var locations = gameWorldService.getPoints(gameWorld, "escape_106").stream()
                .filter(point -> point.getTag().equals(lastZone) ||
                        point.getTag().equals(lastZone.replace("zone-", ""))) // todo: Maybe change to filter via IZone#isInZone
                .map(point -> gameWorldService.getLocation(gameWorld.getWorld(), point))
                .toList();
        var location = CollectionUtils.getRandomElement(locations);
        player.teleport(location);

        ModTransferManager.get().send(SCPChannel.REMOVE_CORROSION, player);
        NBTUtils.removeKey(player, LAST_ZONE_KEY);
        GameUtil.glow(scp106.getPlayer(), player, Long.MAX_VALUE);
    }

    @GenericEventHandler
    public void onPacketBlockChange(AsyncGamePlayerSendPacketEvent<PacketPlayOutBlockChange> event) {
        var player = event.getPlayer();
        if (!players.containsKey(player.getUniqueId())) return;

        var packet = event.getPacket();
        var blockPosition = BlockPosition.fromLong(packet.positionKey);
        var location = MCUtil.toLocation(MCUtil.getNMSWorld(player), blockPosition);

        // todo: check if it is door
        if (location.getBlock().getType() == DoorState.CLOSED.getMaterial()) {
            packet.block = Block.getByCombinedId(0);
        }
    }

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damagerPlayer)) return;
        if (!players.containsKey(damagerPlayer.getUniqueId())) return;

        if (!(event.getEntity() instanceof Player targetPlayer)) return;
        if (NBTUtils.hasKey(targetPlayer, LAST_ZONE_KEY)) return; // Prevent StackOverflowException

        var target = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(targetPlayer);
        if (!GameUtil.isHuman(target)) return;

        var damager = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(damagerPlayer);
        var id = "attack";
        if (cooldownService.hasCooldown(damager, id)) {
            event.setCancelled(true);
        } else {
            cooldownService.setCachedCooldown(damager, id, ATTACK_SPEED.toMillis(), TimeUnit.MILLISECONDS);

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
            ModTransferManager.get().send(SCPChannel.ADD_CORROSION, target);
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

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        var player = event.getEntity();

        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
        var stateMap = scpPlayer.getStateMap();
        stateMap.remove(PlayerState.SCP_106_CORROSION);
        stateMap.remove(PlayerState.SCP_106_INJURY);

        if (NBTUtils.hasKey(player, LAST_ZONE_KEY)) {
            event.getDrops().clear();
            removePlayer(scpPlayer);
        }
    }

    @GenericEventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        var world = dimension.getWorld();
        if (!world.equals(event.getFrom().getWorld())) return;

        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getPlayer());
        removePlayer(scpPlayer);
    }

    @GenericEventHandler
    public void onPlayerAttemptTeleport(PlayerAttemptTeleportEvent event) {
        var world = dimension.getWorld();
        if (world.equals(event.getTo().getWorld())) {
            event.setCancelled(true);
        }
    }

    @GenericEventHandler
    public void onPlayerUseHealingItem(PlayerUseHealingItemEvent event) {
        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getPlayer());
        if (!scpPlayer.getStateMap().containsKey(PlayerState.SCP_106_CORROSION)) return;

        var itemName = event.getItemName();
        if (itemName.equals("adrenaline-syringe")) {
            event.setInstantStaminaRegeneration(SCPPlayer.MAX_STAMINA);
        } else if (itemName.equals("scp-500")) {
            ModTransferManager.get().send(SCPChannel.REMOVE_CORROSION, scpPlayer);
        }
    }

}
