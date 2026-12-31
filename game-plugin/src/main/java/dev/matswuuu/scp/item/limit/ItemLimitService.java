package dev.matswuuu.scp.item.limit;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.configuration.ItemLimitConfig;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.util.HudUtil;
import dev.matswuuu.scp.util.NBTUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class ItemLimitService {

    private final ConfigSupplier<ItemLimitConfig> itemLimitConfig;

    public ItemLimitService(ConfigSupplier<ItemLimitConfig> itemLimitConfig) {
        this.itemLimitConfig = itemLimitConfig;
    }

    /**
     * How many of the given item stack the player can still add considering the limits.
     */
    public int getMaxAddable(Player player, ItemStack itemStack) {
        var itemName = NBTUtils.getString(itemStack, SCPNBT.NAME);
        if (itemName.isBlank()) return itemStack.getAmount();

        var config = itemLimitConfig.get();
        var currentAmounts = countGroupAmounts(player);

        var maxAddable = itemStack.getAmount();
        for (var entry : config.getGroups().entrySet()) {
            var groupId = entry.getKey();
            if (!entry.getValue().contains(itemName)) continue;

            var limit = config.getLimits().getOrDefault(groupId, Integer.MAX_VALUE);
            var current = currentAmounts.getOrDefault(groupId, 0);
            maxAddable = Math.clamp(limit - current, 0, maxAddable);
        }
        return maxAddable;
    }

    /**
     * Adds as much of the given stack as the limits allow and returns the leftover.
     */
    public ItemStack addItem(Player player, ItemStack itemStack, boolean notify) {
        var maxAddable = getMaxAddable(player, itemStack);
        if (maxAddable <= 0) {
            if (notify) {
                HudUtil.sendMessage(SCPi18n.SCP_GAME_ITEM_LIMIT_REACHED, player);
            }
            return itemStack;
        }

        var addable = itemStack.clone();
        addable.setAmount(Math.min(itemStack.getAmount(), maxAddable));

        var leftoverMap = player.getInventory().addItem(addable);
        var leftover = leftoverMap.isEmpty() ? null : leftoverMap.get(0);
        var added = addable.getAmount() - (leftover == null ? 0 : leftover.getAmount());

        if (notify && maxAddable < itemStack.getAmount()) {
            HudUtil.sendMessage(SCPi18n.SCP_GAME_ITEM_LIMIT_REACHED, player);
        }

        var totalLeftover = itemStack.clone();
        totalLeftover.setAmount(itemStack.getAmount() - added);
        return totalLeftover;
    }

    private Map<String, Integer> countGroupAmounts(Player player) {
        var config = itemLimitConfig.get();
        var itemAmounts = new HashMap<String, Integer>();

        for (var itemStack : player.getInventory().getContents()) {
            if (itemStack == null) continue;

            var itemName = NBTUtils.getString(itemStack, SCPNBT.NAME);
            if (itemName.isBlank()) continue;

            itemAmounts.merge(itemName, itemStack.getAmount(), Integer::sum);
        }

        var cursorItem = player.getItemOnCursor();
        if (cursorItem != null) {
            var itemName = NBTUtils.getString(cursorItem, SCPNBT.NAME);
            if (!itemName.isBlank()) {
                itemAmounts.merge(itemName, cursorItem.getAmount(), Integer::sum);
            }
        }

        var amounts = new HashMap<String, Integer>();
        for (var entry : config.getGroups().entrySet()) {
            var total = 0;
            for (var itemName : entry.getValue()) {
                total += itemAmounts.getOrDefault(itemName, 0);
            }
            if (total > 0) {
                amounts.put(entry.getKey(), total);
            }
        }
        return amounts;
    }

}
