package dev.matswuuu.scp.plugin.item.service;

import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.ItemsProperties;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings({"unchecked", "rawtypes"})
public class ItemService {

    Collection<ItemNbtProvider> nbtProviders;
    ItemsProperties itemsProperties;

    public Map<String, ItemDefinition> getItemDefinitions() {
        return itemsProperties.getItems();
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
