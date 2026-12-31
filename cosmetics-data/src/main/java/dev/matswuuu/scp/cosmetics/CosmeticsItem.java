package dev.matswuuu.scp.cosmetics;

import dev.matswuuu.scp.util.i18n.I18nPattern;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CosmeticsItem {

    String name;
    CosmeticsRarity rarity;
    Map<String, Integer> priceMap;

    public String getLocalizedName() {
        return String.format(I18nPattern.COSMETICS_ITEM_NAME, name);
    }

}
