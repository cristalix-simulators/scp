package dev.matswuuu.scp.plugin.cosmetics;

import dev.matswuuu.scp.cosmetics.*;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.plugin.cosmetics.configuration.CosmeticsConfiguration;
import dev.matswuuu.scp.plugin.cosmetics.event.PlayerEquipCosmeticsEvent;
import dev.matswuuu.scp.plugin.cosmetics.event.PlayerRemoveCosmeticsEvent;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
@RequiredArgsConstructor
public class CosmeticsService {

    CosmeticsConfiguration cosmeticsConfiguration;

    @NotNull
    public Map<String, Currency> getCurrencies() {
        return cosmeticsConfiguration.getCurrencyMap();
    }

    @NotNull
    public List<CosmeticsCategory> getCategories() {
        return cosmeticsConfiguration.getCategories();
    }

    @Nullable
    public CosmeticsCategory getCategory(@NotNull String categoryName) {
        return getCategories().stream()
                .filter(c -> c.getName().equals(categoryName))
                .findFirst()
                .orElse(null);
    }

    @Nullable
    public CosmeticsItem getItem(@NotNull String itemName) {
        return getCategories().stream()
                .flatMap(c -> c.getItems().stream())
                .filter(i -> i.getName().equals(itemName))
                .findFirst()
                .orElse(null);
    }

    @Nullable
    public CosmeticsCategory getCategoryByItem(@NotNull String itemName) {
        return getCategories().stream()
                .filter(c -> c.getItems().stream().anyMatch(i -> i.getName().equals(itemName)))
                .findFirst()
                .orElse(null);
    }

    @Nullable
    public Map<String, ? extends CosmeticsProperties> getCosmeticsProperties(CosmeticsType type) {
        return cosmeticsConfiguration.getPropertiesMap(type);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends CosmeticsProperties> T getCosmeticsProperties(CosmeticsType type, String itemName) {
        var propertyMap = cosmeticsConfiguration.getPropertiesMap(type);
        return propertyMap == null ? null :  (T) propertyMap.get(itemName);
    }

    public void equipItem(SCPPlayer gamePlayer, String itemName) {
        var item = getItem(itemName);
        if (item == null) {
            throw new IllegalArgumentException("Item %s not found".formatted(itemName));
        }

        var category = getCategoryByItem(itemName);
        if (category == null) {
            throw new IllegalStateException("Category for item %s not found".formatted(itemName));
        }

        var type = category.getType();
        var properties = getCosmeticsProperties(type, itemName);
        if (properties == null) {
            throw new IllegalStateException("Properties for item %s not found".formatted(itemName));
        }

        var cosmeticsData = gamePlayer.getCosmetics();
        if (!cosmeticsData.getPurchased().contains(itemName)) {
            log.error("Player '{}' tried to select cosmetics item '{}:{}' which he doesn't have",
                    gamePlayer.getId(), type, itemName);
            return;
        }

        cosmeticsData.getSelected().put(type, itemName);
        var player = gamePlayer.getPlayer();
        new PlayerRemoveCosmeticsEvent(player, type).callEvent();
        new PlayerEquipCosmeticsEvent(gamePlayer.getPlayer(), item, type, properties).callEvent();
    }

    public void removeItem(SCPPlayer gamePlayer, CosmeticsType type) {
        var cosmeticsData = gamePlayer.getCosmetics();
        cosmeticsData.getSelected().remove(type);
        var player = gamePlayer.getPlayer();
        new PlayerRemoveCosmeticsEvent(player, type).callEvent();
    }

}
