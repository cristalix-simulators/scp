package dev.matswuuu.scp.plugin.item.service.consumable;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.event.item.healing.PlayerUseHealingItemEvent;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.item.data.consumable.ConsumingItem;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HealingItemService {

    Set<ConsumingItem> items = new HashSet<>();
    SessionPlayerService playerService;

    private boolean activate(ConsumingItem consumingItem) {
        var current = System.currentTimeMillis();
        if (consumingItem.getActivationTime() > current) return false;

        var gamePlayer = playerService.getSessionPlayer(consumingItem.getPlayerId());
        if (gamePlayer == null) return true;

        gamePlayer.setHealth(gamePlayer.getHealth() + consumingItem.getHealthRegeneration());
        gamePlayer.setStamina(gamePlayer.getStamina() + (int) (SCPPlayer.MAX_STAMINA * consumingItem.getStaminaRegeneration()));

        return current > consumingItem.getRemoveTime();
    }

    @BukkitScheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void activate() {
        var removed = items.stream()
                .filter(this::activate)
                .collect(Collectors.toSet());
        items.removeAll(removed);
    }

    public void heal(SCPPlayer gamePlayer) {
        var player = gamePlayer.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        var clone = ItemUtil.clone(itemStack, v -> v.setAmount(1));

        var stateMap = gamePlayer.getStateMap();
        if (stateMap.containsKey(PlayerState.FLASHED)) return;

        var event = new PlayerUseHealingItemEvent(player, itemStack);
        event.callEvent();

        var instantHealthRegeneration = event.getInstantHealthRegeneration();
        var instantStaminaRegeneration = event.getInstantStaminaRegeneration();
        gamePlayer.setHealth(gamePlayer.getHealth() + instantHealthRegeneration);
        gamePlayer.setStamina(gamePlayer.getStamina() + (int) (SCPPlayer.MAX_STAMINA * instantStaminaRegeneration));

        NBTUtils.getNbtTag(itemStack).getList(SCPNBT.HEALING_REMOVE_EFFECTS, 8).list.stream()
                .map(v -> PlayerState.valueOf(((NBTTagString) v).data))
                .forEach(state -> gamePlayer.getStateMap().remove(state));

        var usageDuration = NBTUtils.getLong(clone, SCPNBT.CONSUMABLE_USAGE_DURATION);
        var activationTime = System.currentTimeMillis() + usageDuration;

        if (usageDuration > 0) {
            if (stateMap.containsKey(PlayerState.HEALING)) return;
            stateMap.put(PlayerState.HEALING, activationTime);
            ModTransferManager.get().send(SCPChannel.PLAYER_CONFUSE, player, usageDuration);
            HudUtil.useItem(player, clone, SCPi18n.SCP_GAME_HUD_USE_CONSUMABLE, usageDuration);
        }

        var healthRegeneration = event.getHealthRegeneration();
        var staminaRegeneration = event.getStaminaRegeneration();
        var removeTime = activationTime + NBTUtils.getLong(itemStack, SCPNBT.ACTION_DURATION);
        var consumingItem = new ConsumingItem(gamePlayer.getId(), healthRegeneration, staminaRegeneration, activationTime, removeTime);
        items.add(consumingItem);
        itemStack.setAmount(itemStack.getAmount() - 1);
    }

}
