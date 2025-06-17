package dev.matswuuu.scp.plugin.item.service.consumable;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.item.data.consumable.ConsumingItem;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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

        var itemStack = consumingItem.getItemStack();
        var health = NBTUtils.getInt(itemStack, ItemNBT.HEALING_HEALTH_REGENERATION);
        var stamina = NBTUtils.getInt(itemStack, ItemNBT.HEALING_STAMINA_REGENERATION);

        var gamePlayer = playerService.getSessionPlayer(consumingItem.getPlayerId());
        if (gamePlayer == null) return true;
        gamePlayer.setHealth(gamePlayer.getHealth() + health);
        gamePlayer.setStamina(gamePlayer.getStamina() + stamina);

        return current > consumingItem.getRemoveTime();
    }

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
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
        if (stateMap.containsAnyKey(PlayerState.FLASHED)) return;

        var usageDuration = NBTUtils.getLong(clone, ItemNBT.CONSUMABLE_USAGE_DURATION);
        var activationTime = System.currentTimeMillis() + usageDuration;

        if (usageDuration > 0) {
            if (stateMap.containsAnyKey(PlayerState.HEALING)) return;
            stateMap.put(PlayerState.HEALING, activationTime);

            var itemNbt = NBTUtils.getString(clone, "scp");
            ModTransferManager.get().send(SCPChannel.CONSUMABLE_ITEM_USE, player, itemNbt, usageDuration);
        }

        var consumingItem = new ConsumingItem(gamePlayer.getId(), clone, activationTime);
        items.add(consumingItem);
        itemStack.setAmount(itemStack.getAmount() - 1);
    }

}
