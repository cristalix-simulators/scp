package dev.matswuuu.scp.plugin.item.provider.consumable.healing;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.configuration.consumable.ConsumableItemDefinition;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;

import java.util.ArrayList;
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
            lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.CONSUMABLE_USAGE_DURATION), formatDuration(usageDuration)));
        }
        if (actionDuration.toMillis() > 0) {
            lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.ACTION_DURATION), formatDuration(actionDuration)));
        }
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(T itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.TYPE, new NBTTagString(SCPNBT.CONSUMABLE_TYPE));
        nbtMap.put(SCPNBT.CONSUMABLE_USAGE_DURATION, new NBTTagLong(itemDefinition.getUsageDuration().toMillis()));
        nbtMap.put(SCPNBT.ACTION_DURATION, new NBTTagLong(itemDefinition.getActionDuration().toMillis()));
        return nbtMap;
    }

}
