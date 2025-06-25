package dev.matswuuu.scp.plugin.item.provider.camouflage;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.camouflage.CamouflageItemDefinition;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagList;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.bukkit.Material;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class CamouflageItemNbtProvider extends ItemNbtProvider<CamouflageItemDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof CamouflageItemDefinition;
    }

    @Override
    public List<String> getLore(CamouflageItemDefinition itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.ACTION_DURATION), formatDuration(itemDefinition.getActionDuration())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.COOLDOWN), formatDuration(itemDefinition.getCooldown())));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(CamouflageItemDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.TYPE, new NBTTagString(ItemNBT.CAMOUFLAGE_TYPE));
        nbtMap.put(ItemNBT.ACTION_DURATION, new NBTTagLong(itemDefinition.getActionDuration().toMillis()));
        nbtMap.put(ItemNBT.COOLDOWN, new NBTTagLong(itemDefinition.getCooldown().toMillis()));
        nbtMap.put(ItemNBT.CAMOUFLAGE_ROLES, new NBTTagList(itemDefinition.getRoles()));
        return nbtMap;
    }

    @Override
    public Material getMaterial(CamouflageItemDefinition itemDefinition) {
        return Material.COAL;
    }

}
