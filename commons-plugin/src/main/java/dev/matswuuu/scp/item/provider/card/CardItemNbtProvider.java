package dev.matswuuu.scp.item.provider.card;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.config.ItemDefinition;
import dev.matswuuu.scp.item.config.card.CardItemDefinition;
import dev.matswuuu.scp.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import ru.cristalix.core.i18n.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagInt;
import net.minecraft.server.v1_12_R1.NBTTagString;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CardItemNbtProvider extends ItemNbtProvider<CardItemDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof CardItemDefinition;
    }

    @Override
    public List<String> getLore(CardItemDefinition itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.CARD_ACCESS_LEVEL), itemDefinition.getAccessLevel()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(CardItemDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.TYPE, new NBTTagString(SCPNBT.CARD_TYPE));
        nbtMap.put(SCPNBT.CARD_ACCESS_LEVEL, new NBTTagInt(itemDefinition.getAccessLevel()));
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
