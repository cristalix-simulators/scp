package dev.matswuuu.sprukkit.configuration.bukkit;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.math.NumberUtils;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class ItemStackProperties {

    Material type = Material.AIR;
    int amount = 1;
    short durability;
    String displayName;
    String localizedName;
    boolean unbreakable;
    List<String> lore = List.of();
    List<EnchantmentProperties> enchantments = List.of();
    ItemFlag[] itemFlags = new ItemFlag[0];
    Map<String, String> nbt = Map.of();

    public ItemStack getItemStack() {
        var itemStack = new ItemStack();
        itemStack.setType(type);
        itemStack.setAmount(amount);
        if (durability > 0) itemStack.setDurability(durability);

        var itemMeta = itemStack.getItemMeta();
        if (displayName != null) itemMeta.setDisplayName(displayName);
        if (localizedName != null) itemMeta.setLocalizedName(localizedName);
        if (unbreakable) itemMeta.setUnbreakable(true);
        if (lore != null) itemMeta.setLore(lore);
        for (var properties : enchantments) {
            var enchant = Enchantment.getByName(properties.getName());
            itemMeta.addEnchant(enchant, properties.getLevel(), properties.isForce());
        }

        itemStack.setItemMeta(itemMeta);
        itemStack.addItemFlags(itemFlags);

        var nmsItem = CraftItemStack.asNMSCopy(itemStack);
        var tag = nmsItem.getOrCreateTag();

        for (var e : nbt.entrySet()) {
            var value = e.getValue();
            if (NumberUtils.isParsable(value)) {
                tag.setInt(e.getKey(), Integer.parseInt(value));
            } else {
                tag.setString(e.getKey(), value);
            }
        }

        return CraftItemStack.asBukkitCopy(nmsItem);
    }

    @FieldDefaults(level = AccessLevel.PRIVATE)
    @Data
    public static class EnchantmentProperties {

        String name;
        int level;
        boolean force;

    }

}
