package dev.matswuuu.scp.game.item.tyingdevice;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.common.item.util.NbtUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TyingDeviceService {

    Map<UUID, TyingData> tyingPlayers = new HashMap<>();

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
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

            if (current >= tyingData.finishTime()) {
                finishTying(scpPlayer, targetPlayer, itemStack);
                return true;
            } else {
                return false;
            }
        });
    }

    public boolean isTieable(SCPSessionPlayer scpPlayer,
                             SCPSessionPlayer targetPlayer,
                             ItemStack itemStack) {
        var target = targetPlayer.getPlayer();
        if (target.getGameMode() != GameMode.ADVENTURE) return false;

        var tyableRoles = NBTUtils.getNbtTag(itemStack).getList(SCPNBT.TYABLE_ROLES, 8).list.stream()
                .map(v -> ((NBTTagString) v).data)
                .collect(Collectors.toSet());
        if (!tyableRoles.contains(targetPlayer.getRole().getSubgroup())) return false;

        var playerGroup = scpPlayer.getRole().getGroup();
        var targetGroup = targetPlayer.getRole().getGroup();
        if (targetGroup.equals(GameClass.SCP)) return false;

        // If target can be untied by teammate
        var tied = targetPlayer.getStateMap().containsKey(PlayerState.TIED);
        if (playerGroup.equals(targetGroup) && tied) return true;

        return !playerGroup.equals(targetGroup) && !tied;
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

    public void startTying(SCPPlayer scpPlayer,
                           SCPPlayer targetPlayer,
                           ItemStack itemStack) {
        if (tyingPlayers.containsKey(targetPlayer.getId())) return;

        var player = scpPlayer.getPlayer();
        var target = targetPlayer.getPlayer();

        var duration = NBTUtils.getLong(itemStack, SCPNBT.TYING_DURATION);
        var finishTime = System.currentTimeMillis() + duration;
        var tyingData = new TyingData(scpPlayer.getId(), targetPlayer.getId(), itemStack, finishTime);
        tyingPlayers.put(targetPlayer.getId(), tyingData);

        if (targetPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            HudUtil.useItem(player, itemStack, "развязываете", duration);
            HudUtil.useItem(target, itemStack, "развязывают", duration);
        } else {
            HudUtil.useItem(player, itemStack, "связываете", duration);
            HudUtil.useItem(target, itemStack, "связывают", duration);
        }

        var slowness = NBTUtils.getFloat(itemStack, SCPNBT.TIED_SLOWNESS);
        player.setWalkSpeed(player.getWalkSpeed() * slowness);
        target.setWalkSpeed(target.getWalkSpeed() * slowness);
    }

    private void stopTying(SCPPlayer scpPlayer,
                           SCPPlayer targetPlayer,
                           ItemStack itemStack) {
        var player = scpPlayer.getPlayer();
        var target = targetPlayer.getPlayer();

        var slowness = NBTUtils.getFloat(itemStack, SCPNBT.TIED_SLOWNESS);
        if (player != null) {
            player.setWalkSpeed(player.getWalkSpeed() / slowness);
        }
        if (target != null) {
            target.setWalkSpeed(target.getWalkSpeed() / slowness);
        }

        HudUtil.remove(player, itemStack);
    }

    private void finishTying(SCPPlayer scpPlayer,
                             SCPPlayer targetPlayer,
                             ItemStack itemStack) {
        stopTying(scpPlayer, targetPlayer, itemStack);

        var stateMap = targetPlayer.getStateMap();
        if (stateMap.containsKey(PlayerState.TIED)) {
            stateMap.remove(PlayerState.TIED);
        } else {
            stateMap.put(PlayerState.TIED, Long.MAX_VALUE);
            GameUtil.dropItems(targetPlayer.getPlayer());
        }
    }

}
