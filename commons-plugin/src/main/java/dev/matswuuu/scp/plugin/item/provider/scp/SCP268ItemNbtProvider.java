package dev.matswuuu.scp.plugin.item.provider.scp;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.scp.SCP268ItemDefinition;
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
public class SCP268ItemNbtProvider extends ItemNbtProvider<SCP268ItemDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof SCP268ItemDefinition;
    }

    @Override
    public List<String> getLore(SCP268ItemDefinition itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.ACTION_DURATION), formatDuration(itemDefinition.getActionDuration())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.COOLDOWN), formatDuration(itemDefinition.getCooldown())));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(SCP268ItemDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.TYPE, new NBTTagString(SCPNBT.SCP_268));
        nbtMap.put(SCPNBT.ACTION_DURATION, new NBTTagLong(itemDefinition.getActionDuration().toMillis()));
        nbtMap.put(SCPNBT.COOLDOWN, new NBTTagLong(itemDefinition.getCooldown().toMillis()));
        return nbtMap;
    }

    @Override
    public Material getMaterial(SCP268ItemDefinition itemDefinition) {
        return Material.BLAZE_ROD;
    }

}
