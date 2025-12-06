package dev.matswuuu.scp.game.item.scp;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.game.PlayerGameLifecycle;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP207ManagerImpl implements PlayerGameLifecycle, SCP207Manager {

    private static final float BONUS_SPEED_PERCENT = 0.2F;

    Map<UUID, SCP207Data> players = new HashMap<>();
    DamageService damageService;

    @Override
    public void addEffect(SCPPlayer scpPlayer, ItemStack itemStack) {
        var stateMap = scpPlayer.getStateMap();
        stateMap.remove(PlayerState.SCP_106_CORROSION);
        stateMap.put(PlayerState.SCP_207, Long.MAX_VALUE);
        stateMap.put(PlayerState.UNLIMITED_STAMINA, Long.MAX_VALUE);

        var clone = ItemUtil.clone(itemStack, v -> v.setAmount(1));
        var data = players.compute(scpPlayer.getId(), (_, v) -> v == null ?
                new SCP207Data(clone) : v.setCount(v.getCount() + 1));

        var player = scpPlayer.getPlayer();
        var basicSpeed = scpPlayer.getRole().getWalkSpeed();
        player.setWalkSpeed(basicSpeed + basicSpeed * data.getCount() * BONUS_SPEED_PERCENT);

        scpPlayer.setStamina(SCPPlayer.MAX_STAMINA);
        itemStack.setAmount(itemStack.getAmount() - 1);
    }

    @Override
    public void removeEffect(SCPPlayer scpPlayer) {
        var data = players.remove(scpPlayer.getId());
        if (data == null) return;

        var player = scpPlayer.getPlayer();
        var basicSpeed = scpPlayer.getRole().getWalkSpeed();
        player.setWalkSpeed(player.getWalkSpeed() - basicSpeed * data.getCount() * BONUS_SPEED_PERCENT);

        var stateMap = scpPlayer.getStateMap();
        stateMap.remove(PlayerState.UNLIMITED_STAMINA);
    }

    @Override
    public void stop(GameSCPArena arena) {
        for (var playerId : arena.getPlayersIds()) {
            players.remove(playerId);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        players.remove(player.getId());
    }

    private double getDamage(Player player, ItemStack itemStack) {
        if (player.isSprinting()) {
            return NBTUtils.getDouble(itemStack, SCPNBT.SCP_207_SPRINTING_DAMAGE);
        } else if (player.isSneaking()) {
            return NBTUtils.getDouble(itemStack, SCPNBT.SCP_207_SNEAKING_DAMAGE);
        } else {
            return NBTUtils.getDouble(itemStack, SCPNBT.SCP_207_WALKING_DAMAGE);
        }
    }

    @GenericEventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        var from = event.getFrom();
        var to = event.getTo();
        if (from.getBlockX() == to.getBlockX() &&
                from.getBlockY() == to.getBlockY() &&
                from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        var player = event.getPlayer();
        var scpPlayer = GamePlayerUtil.findGamePlayer(player, SCPSessionPlayer.class);
        if (scpPlayer == null) return;
        var data = players.get(scpPlayer.getId());
        if (data == null) return;

        // If effect was removed (e.g. by SCP-106)
        if (!scpPlayer.getStateMap().containsKey(PlayerState.SCP_207)) {
            removeEffect(scpPlayer);
            return;
        }

        var damage = getDamage(player, data.getItemStack());
        damageService.damage(player, null, damage, false);
    }

    @Accessors(chain = true)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @Data
    private static class SCP207Data {

        ItemStack itemStack;

        @NonFinal
        int count = 1;

    }

}
