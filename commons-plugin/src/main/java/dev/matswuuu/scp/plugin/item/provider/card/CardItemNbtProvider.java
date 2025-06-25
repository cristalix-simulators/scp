package dev.matswuuu.scp.plugin.item.provider.card;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.card.CardItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.consumable.HealingItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.linkingdevice.LinkingDeviceDefinition;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagInt;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class CardItemNbtProvider extends ItemNbtProvider<CardItemDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof CardItemDefinition;
    }

    @Override
    public List<String> getLore(CardItemDefinition itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.CARD_ACCESS_LEVEL), itemDefinition.getAccessLevel()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(CardItemDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.TYPE, new NBTTagString(ItemNBT.CARD_TYPE));
        nbtMap.put(ItemNBT.CARD_ACCESS_LEVEL, new NBTTagInt(itemDefinition.getAccessLevel()));
        return nbtMap;
    }

    @Override
    public String getLocalizedName(CardItemDefinition itemDefinition) {
        var localizedName = itemDefinition.getLocalizedName();
        if (localizedName != null && !localizedName.isBlank()) {
            return localizedName;
        }

        var key = I18nPattern.ITEM_LOCALIZED_NAME.formatted("card");
        return I18n.of(key, itemDefinition.getAccessLevel());
    }

}
