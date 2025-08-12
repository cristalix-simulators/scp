package dev.matswuuu.scp.plugin.util;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

@UtilityClass
public class ItemUtil {

    public String getItemType(Player player) {
        var itemStack = player.getInventory().getItemInMainHand();
        return getItemType(itemStack);
    }

    public String getItemType(ItemStack itemStack) {
        return NBTUtils.getString(itemStack, SCPNBT.TYPE);
    }

    public String getItemName(ItemStack itemStack) {
        return NBTUtils.getString(itemStack, SCPNBT.NAME);
    }

    public ItemStack clone(ItemStack itemStack, Consumer<ItemStack> consumer) {
        var clone = itemStack.clone();
        consumer.accept(clone);
        return clone;
    }

}
