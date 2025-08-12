package dev.matswuuu.scp.plugin.item.service.weapon.gun;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MicroHIDManager {

    Map<UUID, MicroHIDData> players = new HashMap<>();
    SessionPlayerService playerService;
    GunService gunService;

    private boolean shoot(SCPPlayer scpPlayer, ItemStack microHID, MicroHIDData data) {
        var state = data.getState();
        var passed = System.currentTimeMillis() - data.getStartTime();

        var preparingTime = NBTUtils.getLong(microHID, SCPNBT.MICRO_HID_PREPARING_TIME);
        var shootingTime = NBTUtils.getLong(microHID, SCPNBT.MICRO_HID_SHOOTING_TIME);
        var stoppingTime = NBTUtils.getLong(microHID, SCPNBT.MICRO_HID_STOPPING_TIME);

        if (state == MicroHidState.PREPARING) {
            if (passed >= preparingTime) {
                data.setState(MicroHidState.SHOOTING);
                HudUtil.useItem(scpPlayer.getPlayer(), microHID, SCPi18n.SCP_GAME_HUD_MICRO_HID_SHOOTING, shootingTime);
            }
            return false;
        } else if (state == MicroHidState.SHOOTING) {
            if (passed - preparingTime >= shootingTime) {
                data.setState(MicroHidState.STOPPING);
                HudUtil.useItem(scpPlayer.getPlayer(), microHID, SCPi18n.SCP_GAME_HUD_MICRO_HID_STOPPING, stoppingTime);
            }
            gunService.shoot(scpPlayer, microHID);
            return false;
        } else if (state == MicroHidState.STOPPING) {
            return passed - preparingTime - shootingTime >= stoppingTime;
        } else if (state == MicroHidState.FORCE_STOPPING) {
            return System.currentTimeMillis() >= data.getEndTime();
        }

        throw new IllegalStateException("Unknown state %s".formatted(state));
    }

    @BukkitSync
    @Scheduled(fixedRate = 100)
    public void shoot() {
        players.entrySet().removeIf(e -> {
            var player = Bukkit.getPlayer(e.getKey());
            if (player == null) return true;

            var scpPlayer = playerService.getSessionPlayer(player);
            var microHID = player.getInventory().getItemInMainHand();
            return shoot(scpPlayer, microHID, e.getValue());
        });
    }

    public void useMicroHID(SCPPlayer scpPlayer) {
        var player = scpPlayer.getPlayer();
        var playerId = player.getUniqueId();
        if (players.containsKey(playerId)) return;

        var microHID = player.getInventory().getItemInMainHand();
        var preparingTime = NBTUtils.getLong(microHID, SCPNBT.MICRO_HID_PREPARING_TIME);
        var shootingTime = NBTUtils.getLong(microHID, SCPNBT.MICRO_HID_SHOOTING_TIME);
        var stoppingTime = NBTUtils.getLong(microHID, SCPNBT.MICRO_HID_STOPPING_TIME);

        var stateMap = scpPlayer.getStateMap();
        var end = System.currentTimeMillis() + preparingTime + shootingTime + stoppingTime;
        stateMap.put(PlayerState.SLOT_FOCUSED, end);

        players.put(playerId, new MicroHIDData(end));
        HudUtil.useItem(player, microHID, SCPi18n.SCP_GAME_HUD_MICRO_HID_PREPARING, preparingTime);
    }

    public void stopMicroHID(Player player) {
        var data = players.get(player.getUniqueId());
        if (data == null) return;

        var microHID = player.getInventory().getItemInMainHand();
        var damage = NBTUtils.getInt(microHID, SCPNBT.GUN_DAMAGE);
        damage -= NBTUtils.getInt(microHID, SCPNBT.MICRO_HID_DAMAGE_REDUCTION);
        microHID = NBTUtils.setInt(microHID, SCPNBT.GUN_DAMAGE, damage);

        player.getInventory().setItemInMainHand(microHID);
        data.setState(MicroHidState.FORCE_STOPPING);

        var stoppingTime = NBTUtils.getLong(microHID, SCPNBT.MICRO_HID_STOPPING_TIME);
        var end = System.currentTimeMillis() + stoppingTime;
        data.setEndTime(end);
        HudUtil.useItem(player, microHID, SCPi18n.SCP_GAME_HUD_MICRO_HID_STOPPING, stoppingTime);

        var scpPlayer = playerService.getSessionPlayer(player);
        var stateMap = scpPlayer.getStateMap();
        stateMap.put(PlayerState.SLOT_FOCUSED, end);
    }

    private enum MicroHidState {
        PREPARING,
        SHOOTING,
        STOPPING,
        FORCE_STOPPING,
    }

    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Data
    private static class MicroHIDData {

        long startTime = System.currentTimeMillis();

        @NonFinal
        long endTime;
        @NonFinal
        MicroHidState state = MicroHidState.PREPARING;

        public MicroHIDData(long endTime) {
            this.endTime = endTime;
        }

    }

}
