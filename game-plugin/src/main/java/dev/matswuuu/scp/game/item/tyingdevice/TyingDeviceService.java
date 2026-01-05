package dev.matswuuu.scp.game.item.tyingdevice;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.player.GameSessionPlayerService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.role.reborn.RebornService;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TyingDeviceService {

    Map<UUID, TyingData> tyingPlayers = new HashMap<>();
    GameSessionPlayerService playerService;
    RebornService rebornService;

    @BukkitScheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void update() {
        var current = System.currentTimeMillis();
        tyingPlayers.values().removeIf(tyingData -> {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(tyingData.playerId());
            var targetPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(tyingData.targetId());
            var itemStack = tyingData.itemStack();

            var player = scpPlayer.getPlayer();
            var target = targetPlayer.getPlayer();
            if (!GameUtil.isAlive(player) || !GameUtil.isAlive(target)) {
                stopTying(scpPlayer, targetPlayer, itemStack);
                return true;
            }

            if (getTargetPlayer(scpPlayer, itemStack) != target) {
                stopTying(scpPlayer, targetPlayer, itemStack);
                return true;
            }

            var inventory = player.getInventory();

            // If player switched slot
            if (inventory.getHeldItemSlot() != tyingData.inventorySlot()) {
                stopTying(scpPlayer, targetPlayer, itemStack);
                return true;
            }

            // If player dropped item
            if (!inventory.getItemInMainHand().equals(itemStack)) {
                stopTying(scpPlayer, targetPlayer, itemStack);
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
        var target = targetPlayer.getPlayer();
        if (target.getGameMode() != GameMode.ADVENTURE) return false;

        var playerGroup = scpPlayer.getRole().getGroup();
        var targetGroup = targetPlayer.getRole().getGroup();
        if (targetGroup.equals(GameClass.SCP)) return false;

        // If target can be untied by teammate
        var tied = targetPlayer.getStateMap().containsKey(PlayerState.TIED);
        var data = targetPlayer.<TyingData>getMetadata(SCPNBT.TIED_DATA);
        var owner = data == null ? null : data.playerId();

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

            var t = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(tyingData.targetId());
            finishTying(scpPlayer, t, tyingData);
            return true;
        });

        // Add player
        var inventory = player.getInventory();
        var slot = inventory.getHeldItemSlot();
        var itemStack = inventory.getItemInMainHand();
        var duration = NBTUtils.getLong(itemStack, SCPNBT.TYING_DURATION);
        var finishTime = System.currentTimeMillis() + duration;
        var tyingData = new TyingData(
                scpPlayer.getId(), targetPlayer.getId(), itemStack, slot, finishTime);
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

        var slowness = 1 - NBTUtils.getFloat(itemStack, SCPNBT.TIED_SLOWNESS);
        if (player != null) {
            scpPlayer.setWalkSpeed(player.getWalkSpeed() / slowness);
            HudUtil.remove(player, itemStack);
        }
        if (target != null) {
            targetPlayer.setWalkSpeed(target.getWalkSpeed() / slowness);
            HudUtil.remove(target, itemStack);
        }
    }

    private void finishTying(SCPSessionPlayer scpPlayer,
                             SCPSessionPlayer targetPlayer,
                             TyingData data) {
        stopTying(scpPlayer, targetPlayer, data.itemStack());

        var stateMap = targetPlayer.getStateMap();
        if (stateMap.containsKey(PlayerState.TIED)) {
            untie(targetPlayer);
        } else {
            targetPlayer.putMetadata(SCPNBT.TIED_DATA, data);
            stateMap.put(PlayerState.TIED, Long.MAX_VALUE);
            GameUtil.dropItems(targetPlayer.getPlayer());
            playerService.setNameTags(targetPlayer, List.of(SCPi18n.SCP_GAME_PLAYER_NAME_TIED));
            rebornService.changeTiedProbability(targetPlayer, true);
        }
    }

    private void untie(SCPSessionPlayer targetPlayer) {
        targetPlayer.getStateMap().remove(PlayerState.TIED);
        playerService.setNameTags(targetPlayer, Collections.emptyList());
        rebornService.changeTiedProbability(targetPlayer, false);
    }

    public void untieAll(GameSCPArena arena, SCPSessionPlayer ownerPlayer) {
        var ownerId = ownerPlayer.getId();

        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var data = scpPlayer.<TyingData>getMetadata(SCPNBT.TIED_DATA);
            if (data == null) continue;
            if (data.playerId().equals(ownerId)) {
                untie(scpPlayer);
            }
        }
    }

}
