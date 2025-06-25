package dev.matswuuu.scp.plugin.item.provider.scp;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.scp.SCP207ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.scp.SCP268ItemDefinition;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagDouble;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.bukkit.Material;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class SCP207ItemNbtProvider extends ItemNbtProvider<SCP207ItemDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof SCP207ItemDefinition;
    }

    @Override
    public List<String> getLore(SCP207ItemDefinition itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.SCP_207_SPRINTING_DAMAGE), itemDefinition.getSprintingDamage()));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.SCP_207_WALKING_DAMAGE), itemDefinition.getWalkingDamage()));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.SCP_207_SNEAKING_DAMAGE), itemDefinition.getSneakingDamage()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(SCP207ItemDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.TYPE, new NBTTagString(ItemNBT.SCP_207));
        nbtMap.put(ItemNBT.SCP_207_SPRINTING_DAMAGE, new NBTTagDouble(itemDefinition.getSprintingDamage()));
        nbtMap.put(ItemNBT.SCP_207_WALKING_DAMAGE, new NBTTagDouble(itemDefinition.getWalkingDamage()));
        nbtMap.put(ItemNBT.SCP_207_SNEAKING_DAMAGE, new NBTTagDouble(itemDefinition.getSneakingDamage()));
        return nbtMap;
    }

}
