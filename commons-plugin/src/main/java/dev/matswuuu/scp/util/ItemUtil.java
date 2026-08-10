package dev.matswuuu.scp.util;

import com.destroystokyo.paper.profile.PlayerProfile;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.util.NBTUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.function.Consumer;
import java.util.function.Supplier;

@UtilityClass
public class ItemUtil {

    public ItemStack createPlayerHead(PlayerProfile profile) {
        var head = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
        var meta = (SkullMeta) head.getItemMeta();
        meta.setPlayerProfile(profile);
        head.setItemMeta(meta);
        return head;
    }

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

    private ItemStack setNbt(Player player,
                             ItemStack itemStack,
                             Supplier<ItemStack> supplier) {
        var inventory = player.getInventory();
        var index = inventory.first(itemStack);
        inventory.removeItem(itemStack);
        var newItem = supplier.get();
        inventory.setItem(index, newItem);
        return newItem;
    }

    public ItemStack setNbt(Player player, ItemStack itemStack,
                            String key, String value) {
        return setNbt(player, itemStack, () -> NBTUtils.setString(itemStack, key, value));
    }

    public ItemStack setNbt(Player player, ItemStack itemStack,
                            String key, boolean value) {
        return setNbt(player, itemStack, () -> NBTUtils.setBoolean(itemStack, key, value));
    }

}
