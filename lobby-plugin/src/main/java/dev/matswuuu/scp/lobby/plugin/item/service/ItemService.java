package dev.matswuuu.scp.lobby.plugin.item.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemsProperties;
import dev.matswuuu.scp.lobby.plugin.item.data.AbstractItem;
import dev.matswuuu.scp.lobby.plugin.item.provider.ItemNbtProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.core.item.ItemStackSerializer;

import java.util.Collection;
import java.util.Map;

//@EnableConfigurationProperties(ItemsProperties.class)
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

        return ItemModifier.modifier()
                .type(Material.CLAY_BALL)
                .amount(1)
                .nbt(nbtProvider.getNbtTag(itemDefinition))
                .get();
    }

}
