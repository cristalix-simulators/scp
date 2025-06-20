package dev.matswuuu.scp.plugin.item.provider.scp;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.scp.SCP428VItemDefinition;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.bukkit.Material;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class SCP428VItemNbtProvider extends ItemNbtProvider<SCP428VItemDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof SCP428VItemDefinition;
    }

    @Override
    public List<String> getLore(SCP428VItemDefinition itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.SCP_428_V_TIME), formatDuration(itemDefinition.getTravelTime())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.COOLDOWN), formatDuration(itemDefinition.getCooldown())));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(SCP428VItemDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.TYPE, new NBTTagString(ItemNBT.SCP_428_V));
        nbtMap.put(ItemNBT.SCP_428_V_TIME, new NBTTagLong(itemDefinition.getTravelTime().toMillis()));
        nbtMap.put(ItemNBT.COOLDOWN, new NBTTagLong(itemDefinition.getCooldown().toMillis()));
        return nbtMap;
    }

    @Override
    public Material getMaterial(SCP428VItemDefinition itemDefinition) {
        return Material.FLINT;
    }

}
