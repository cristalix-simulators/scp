package dev.matswuuu.scp.item.tyingdevice;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.player.GameSessionPlayerService;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.role.reborn.RebornService;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.util.HudUtil;
import dev.matswuuu.scp.util.ItemUtil;
import dev.matswuuu.scp.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.core.event.EventContext;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TyingDeviceService implements GameLifecycle {

    Map<UUID, TyingData> tyingPlayers = new HashMap<>();
    GameSessionPlayerService playerService;
    RebornService rebornService;

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();

        context.every(10, _ -> update());

        context.subscribe(PlayerDeathEvent.class, event -> {
            var gamePlayer = event.getEntity().<SCPSessionPlayer>getBungeePlayer();
            untieAll(arena, gamePlayer);
        });

        context.subscribe(PlayerInteractAtEntityEvent.class, event -> {
            if (event.getHand() != EquipmentSlot.HAND) return;

            var player = event.getPlayer();
            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            if (scpPlayer.getRole().getGroup().equals(GameClass.SCP)) return;

            var stateMap = scpPlayer.getStateMap();
            if (stateMap.containsKey(PlayerState.SLOT_FOCUSED)) return;

            var itemStack = player.getInventory().getItemInMainHand();
            if (!ItemUtil.getItemType(itemStack).equals(SCPNBT.TYING_DEVICE_TYPE)) return;

            var rightClicked = event.getRightClicked();
            if (!(rightClicked instanceof Player target)) return;

            var targetPlayer = target.<SCPSessionPlayer>getBungeePlayer();
            if (!isTieable(scpPlayer, targetPlayer)) return;

            startTying(scpPlayer, targetPlayer);
        });
    }

    public void update() {
        var current = System.currentTimeMillis();
        tyingPlayers.values().removeIf(tyingData -> {
            Player player = Bukkit.getPlayer(tyingData.playerId());
            if (player == null) return true;

            var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
            var targetPlayer = Bukkit.getPlayer(tyingData.targetId()).<SCPSessionPlayer>getBungeePlayer();
            var itemStack = tyingData.itemStack();

            var target = targetPlayer.getPlayer();
            if (!GameUtil.isAlive(player) || !GameUtil.isAlive(target)) {
                stopTying(scpPlayer, targetPlayer, tyingData);
                return true;
            }

            if (getTargetPlayer(scpPlayer, itemStack) != target) {
                stopTying(scpPlayer, targetPlayer, tyingData);
                return true;
            }

            var inventory = player.getInventory();

            // If player switched slot
            if (inventory.getHeldItemSlot() != tyingData.inventorySlot()) {
                stopTying(scpPlayer, targetPlayer, tyingData);
                return true;
            }

            // If player dropped item
            if (!inventory.getItemInMainHand().equals(itemStack)) {
                stopTying(scpPlayer, targetPlayer, tyingData);
                return true;
            }

            if (current >= tyingData.finishTime()) {
                finishTying(scpPlayer, targetPlayer, tyingData);
                return true;
            } else {
                return false;
            }
        });
    }

    public boolean isTieable(SCPSessionPlayer scpPlayer, SCPSessionPlayer targetPlayer) {
        if (!targetPlayer.isAlive()) return false;

        var playerGroup = scpPlayer.getRole().getGroup();
        var targetGroup = targetPlayer.getRole().getGroup();
        if (targetGroup.equals(GameClass.SCP)) return false;

        // If target can be untied by teammate
        var tied = targetPlayer.getStateMap().containsKey(PlayerState.TIED);
        var owner = targetPlayer.<UUID>getMetadata(SCPNBT.TIED_DATA);

        if (playerGroup.equals(targetGroup)) {
            if (tied) {
                return true;
            }
            if (owner != null && owner.equals(scpPlayer.getId())) {
                return true;
            }
        }

        return !playerGroup.equals(targetGroup) &&
                (!tied || (owner != null && owner.equals(scpPlayer.getId())));
    }

    public Player getTargetPlayer(SCPSessionPlayer scpPlayer, ItemStack itemStack) {
        var player = scpPlayer.getPlayer();
        var world = player.getWorld();
        var start = player.getLocation().clone().add(0, 1.5, 0);
        var direction = player.getEyeLocation().getDirection().normalize();

        var steps = NBTUtils.getInt(itemStack, SCPNBT.MAX_DISTANCE);
        while (steps > 0) {
            if (start.getBlock().getType().isSolid()) break;

            var nearbyPlayers = world.getNearbyPlayers(start, 0.2, 0.1, 0.2);
            for (var nearby : nearbyPlayers) {
                if (nearby.equals(player)) continue;
                return nearby;
            }

            start.add(direction);
            steps--;
        }

        return null;
    }

    public void startTying(SCPSessionPlayer scpPlayer, SCPSessionPlayer targetPlayer) {
        if (tyingPlayers.containsKey(targetPlayer.getId())) return;

        var player = scpPlayer.getPlayer();
        var target = targetPlayer.getPlayer();

        // Stop tying players
        var playerId = scpPlayer.getId();
        tyingPlayers.values().removeIf(tyingData -> {
            if (!tyingData.playerId().equals(playerId)) return false;

            var t = Bukkit.getPlayer(tyingData.targetId()).<SCPSessionPlayer>getBungeePlayer();
            stopTying(scpPlayer, t, tyingData);
            return true;
        });

        // Add player
        var inventory = player.getInventory();
        var slot = inventory.getHeldItemSlot();
        var itemStack = inventory.getItemInMainHand();
        var duration = NBTUtils.getLong(itemStack, SCPNBT.TYING_DURATION);
        var finishTime = System.currentTimeMillis() + duration;
        var tyingData = new TyingData(
                scpPlayer.getId(), targetPlayer.getId(), itemStack, slot, finishTime,
                player.getWalkSpeed(), target.getWalkSpeed());
        tyingPlayers.put(targetPlayer.getId(), tyingData);

        if (targetPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            HudUtil.useItem(player, itemStack, SCPi18n.SCP_ITEM_TYING_DEVICE_STATE_UNTYING, duration);
            HudUtil.useItem(target, itemStack, SCPi18n.SCP_ITEM_TYING_DEVICE_STATE_BEING_UNTIED, duration);
        } else {
            HudUtil.useItem(player, itemStack, SCPi18n.SCP_ITEM_TYING_DEVICE_STATE_TYING, duration);
            HudUtil.useItem(target, itemStack, SCPi18n.SCP_ITEM_TYING_DEVICE_STATE_BEING_TIED, duration);
        }

        var slowness = 1 - NBTUtils.getFloat(itemStack, SCPNBT.TIED_SLOWNESS);
        scpPlayer.setWalkSpeed(player.getWalkSpeed() * slowness);
        targetPlayer.setWalkSpeed(target.getWalkSpeed() * slowness);
    }

    private void stopTying(SCPSessionPlayer scpPlayer,
                           SCPSessionPlayer targetPlayer,
                           ItemStack itemStack) {
        var player = scpPlayer.getPlayer();
        var target = targetPlayer.getPlayer();

        if (player != null) {
            HudUtil.remove(player, itemStack);
        }
        if (target != null) {
            HudUtil.remove(target, itemStack);
        }
    }

    private void stopTying(SCPSessionPlayer scpPlayer,
                           SCPSessionPlayer targetPlayer,
                           TyingData data) {
        var player = scpPlayer.getPlayer();
        var target = targetPlayer.getPlayer();

        if (player != null) {
            scpPlayer.setWalkSpeed(data.playerOriginalSpeed());
        }
        if (target != null) {
            targetPlayer.setWalkSpeed(data.targetOriginalSpeed());
        }
        stopTying(scpPlayer, targetPlayer, data.itemStack());
    }

    private void finishTying(SCPSessionPlayer scpPlayer,
                             SCPSessionPlayer targetPlayer,
                             TyingData data) {
        stopTying(scpPlayer, targetPlayer, data);

        var stateMap = targetPlayer.getStateMap();
        if (stateMap.containsKey(PlayerState.TIED)) {
            untie(targetPlayer);
        } else {
            targetPlayer.putMetadata(SCPNBT.TIED_DATA, data.playerId());
            stateMap.put(PlayerState.TIED, Long.MAX_VALUE);
            GameUtil.dropItems(targetPlayer.getPlayer());
            playerService.setNameTags(targetPlayer, List.of(SCPi18n.SCP_GAME_PLAYER_NAME_TIED));
            rebornService.changeTiedProbability(targetPlayer, true);
        }
    }

    private void untie(SCPSessionPlayer targetPlayer) {
        targetPlayer.getStateMap().remove(PlayerState.TIED);
        targetPlayer.removeMetadata(SCPNBT.TIED_DATA);
        playerService.setNameTags(targetPlayer, Collections.emptyList());
        rebornService.changeTiedProbability(targetPlayer, false);
    }

    public void untieAll(GameSCPArena arena, SCPSessionPlayer ownerPlayer) {
        var ownerId = ownerPlayer.getId();

        for (var scpPlayer : arena.<SCPSessionPlayer>getSCPPlayers()) {
            var data = scpPlayer.<UUID>getMetadata(SCPNBT.TIED_DATA);
            if (data == null) continue;
            if (data.equals(ownerId)) {
                untie(scpPlayer);
            }
        }
    }

    public void cancelTying(SCPSessionPlayer player) {
        var playerId = player.getId();
        tyingPlayers.entrySet().removeIf(entry -> {
            var data = entry.getValue();
            if (!data.playerId().equals(playerId) && !data.targetId().equals(playerId)) return false;

            var playerBukkit = Bukkit.getPlayer(data.playerId());
            var targetBukkit = Bukkit.getPlayer(data.targetId());
            if (playerBukkit != null && targetBukkit != null) {
                var tier = playerBukkit.<SCPSessionPlayer>getBungeePlayer();
                var target = targetBukkit.<SCPSessionPlayer>getBungeePlayer();
                stopTying(tier, target, data);
            }
            return true;
        });
    }

}
