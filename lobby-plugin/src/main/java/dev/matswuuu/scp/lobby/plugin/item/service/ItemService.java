package dev.matswuuu.scp.lobby.plugin.item.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemsProperties;
import dev.matswuuu.scp.lobby.plugin.item.data.AbstractItem;
import dev.matswuuu.scp.lobby.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.core.item.ItemStackSerializer;

import java.util.Collection;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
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
                .orElseThrow();

        var itemStack = new ItemStack(Material.CLAY_BALL, 1);

        var nmsItem = CraftItemStack.asNMSCopy(itemStack);
        nmsItem.setTag(nbtProvider.getNbtTag(itemDefinition));
        itemStack = CraftItemStack.asBukkitCopy(nmsItem);

        var itemMeta = itemStack.getItemMeta();
        itemMeta.setLocalizedName(I18nPattern.ITEM_LOCALIZED_NAME.formatted(itemName));
        itemMeta.setLore(nbtProvider.getLore(itemDefinition));
        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }

}
