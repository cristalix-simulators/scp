package dev.matswuuu.scp.item.service;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.item.config.ItemDefinition;
import dev.matswuuu.scp.item.config.ItemConfig;
import dev.matswuuu.scp.item.provider.ItemNbtProvider;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@SuppressWarnings({"unchecked", "rawtypes"})
public class ItemService {

    private final Collection<ItemNbtProvider> nbtProviders = new HashSet<>();
    private final ConfigSupplier<ItemConfig> itemConfig;

    public ItemService(ConfigSupplier<ItemConfig> itemConfig) {
        this.itemConfig = itemConfig;
    }

    public void registerProvider(ItemNbtProvider provider) {
        nbtProviders.add(provider);
    }

    public Map<String, ItemDefinition> getItemDefinitions() {
        return itemConfig.get().getItems();
    }

    public ItemStack getItemStack(String itemName) {
        var itemDefinition = getItemDefinitions().get(itemName);
        var nbtProvider = nbtProviders.stream()
                .filter(v -> v.match(itemDefinition))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item %s not found".formatted(itemName)));

        var itemStack = new ItemStack();
        itemStack.setType(nbtProvider.getMaterial(itemDefinition));
        itemStack.setAmount(1);

        var nmsItem = CraftItemStack.asNMSCopy(itemStack);
        nmsItem.setTag(nbtProvider.getNbtTag(itemDefinition));
        itemStack = CraftItemStack.asBukkitCopy(nmsItem);

        var itemMeta = itemStack.getItemMeta();
        itemMeta.setLocalizedName(nbtProvider.getLocalizedName(itemDefinition));
        itemMeta.setLore(nbtProvider.getLore(itemDefinition));
        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }

    public Map<ItemGroup, List<ItemStack>> getItemGroups(Collection<ItemGroup> groups) {
        var groupMap = new EnumMap<ItemGroup, List<ItemStack>>(ItemGroup.class);
        for (var itemDefinition : getItemDefinitions().values()) {
            var itemGroup = itemDefinition.getGroup();
            if (!groups.contains(itemGroup)) continue;

            var itemName = itemDefinition.getName();
            var itemStack = getItemStack(itemName);
            groupMap.computeIfAbsent(itemGroup, _ -> new ArrayList<>()).add(itemStack);
        }
        return groupMap;
    }

}
