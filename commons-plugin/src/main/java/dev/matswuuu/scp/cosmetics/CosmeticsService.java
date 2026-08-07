package dev.matswuuu.scp.cosmetics;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.config.CosmeticsConfig;
import dev.matswuuu.scp.player.SCPPlayer;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class CosmeticsService {

    private final Map<CosmeticsType, CosmeticsHandler> handlers = new EnumMap<>(CosmeticsType.class);
    private final ConfigSupplier<CosmeticsConfig> cosmeticsConfig;

    public CosmeticsService(ConfigSupplier<CosmeticsConfig> cosmeticsConfig) {
        this.cosmeticsConfig = cosmeticsConfig;
    }

    public void registerHandler(CosmeticsType type, CosmeticsHandler handler) {
        handlers.put(type, handler);
    }

    @NotNull
    public Map<String, Currency> getCurrencies() {
        return cosmeticsConfig.get().getCurrencyMap();
    }

    @NotNull
    public List<CosmeticsCategory> getCategories() {
        return cosmeticsConfig.get().getCategories();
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
        return cosmeticsConfig.get().getPropertiesMap(type);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends CosmeticsProperties> T getCosmeticsProperties(CosmeticsType type, String itemName) {
        var propertyMap = cosmeticsConfig.get().getPropertiesMap(type);
        return propertyMap == null ? null : (T) propertyMap.get(itemName);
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

        CosmeticsHandler handler = handlers.get(type);
        handler.onRemove(gamePlayer, type);
        handler.onEquip(gamePlayer, type, properties);
    }

    public void removeItem(SCPPlayer gamePlayer, CosmeticsType type) {
        var cosmeticsData = gamePlayer.getCosmetics();
        cosmeticsData.getSelected().remove(type);

        CosmeticsHandler handler = handlers.get(type);
        if (handler == null) return;
        handler.onRemove(gamePlayer, type);
    }

    public void handlePlayerLeft(SCPPlayer gamePlayer) {
        handlers.forEach((type, handler) -> handler.onLeft(gamePlayer, type));
    }

}
