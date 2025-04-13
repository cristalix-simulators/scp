package dev.matswuuu.scp.lobby.plugin.item.provider.consumable.healing;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.consumable.ConsumableItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.consumable.HealingItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.lobby.plugin.util.FormatUtil;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class ConsumableItemNbtProvider<T extends ConsumableItemDefinition>
        extends ItemNbtProvider<T> {

    @Override
    public List<String> getLore(T itemDefinition) {
        var lore = new ArrayList<String>();
        var usageDuration = itemDefinition.getUsageDuration();
        var actionDuration = itemDefinition.getActionDuration();

        if (usageDuration.toMillis() > 0) {
            lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.CONSUMABLE_USAGE_DURATION), formatDuration(usageDuration)));
        }
        if (actionDuration.toMillis() > 0) {
            lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.CONSUMABLE_ACTION_DURATION), formatDuration(actionDuration)));
        }
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(T itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.TYPE, new NBTTagString(ItemNBT.CONSUMABLE_TYPE));
        nbtMap.put(ItemNBT.CONSUMABLE_USAGE_DURATION, new NBTTagLong(itemDefinition.getUsageDuration().toMillis()));
        nbtMap.put(ItemNBT.CONSUMABLE_ACTION_DURATION, new NBTTagLong(itemDefinition.getActionDuration().toMillis()));
        return nbtMap;
    }

}
