package dev.matswuuu.scp.lobby.plugin.item.service.consumable;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.Costyl;
import dev.matswuuu.scp.lobby.plugin.PlayerState;
import dev.matswuuu.scp.lobby.plugin.SCPGamePlayer;
import dev.matswuuu.scp.lobby.plugin.item.data.consumable.ConsumingItem;
import dev.matswuuu.scp.lobby.plugin.item.data.weapon.grenade.ThrownGrenade;
import dev.matswuuu.scp.plugin.utils.collection.CollectionUtils;
import dev.matswuuu.scp.util.MessageChannel;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.IServerPlatform;
import ru.cristalix.core.multiarena.Arena;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HealingItemService {

    Set<ConsumingItem> items = new HashSet<>();

    private boolean activate(ConsumingItem consumingItem) {
        var current = System.currentTimeMillis();
        if (consumingItem.getActivationTime() > current) return false;

        var itemStack = consumingItem.getItemStack();
        var health = NBTUtils.getInt(itemStack, ItemNBT.HEALING_HEALTH_REGENERATION);
        var stamina = NBTUtils.getInt(itemStack, ItemNBT.HEALING_STAMINA_REGENERATION);

        var gamePlayer = Costyl.players.get(consumingItem.getPlayerId());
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

    public void heal(SCPGamePlayer gamePlayer) {
        var player = gamePlayer.getPlayer();
        var item = player.getInventory().getItemInMainHand();
        if (item == null) return;

        var stateMap = gamePlayer.getStateMap();
        if (stateMap.containsAnyKey(PlayerState.FLASHED)) return;

        var usageDuration = NBTUtils.getLong(item, ItemNBT.CONSUMABLE_USAGE_DURATION);
        var activationTime = System.currentTimeMillis() + usageDuration;

        if (usageDuration > 0) {
            if (stateMap.containsAnyKey(PlayerState.HEALING)) return;
            stateMap.put(PlayerState.HEALING, activationTime);

            var itemNbt = NBTUtils.getString(item, "scp");
            ModTransferManager.get().send(MessageChannel.CONSUMABLE_ITEM_USE, player, itemNbt, usageDuration);
        }

        var consumingItem = new ConsumingItem(gamePlayer.getId(), item, activationTime);
        items.add(consumingItem);
    }

}
