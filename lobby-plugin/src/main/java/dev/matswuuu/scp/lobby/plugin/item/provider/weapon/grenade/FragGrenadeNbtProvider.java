package dev.matswuuu.scp.lobby.plugin.item.provider.weapon.grenade;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.grenade.FragGrenadeDefinition;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagDouble;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class FragGrenadeNbtProvider extends GrenadeNbtProvider<FragGrenadeDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof FragGrenadeDefinition;
    }

    @Override
    public List<String> getLore(FragGrenadeDefinition itemDefinition) {
        var lore = super.getLore(itemDefinition);
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.FRAG_GRENADE_MAX_DAMAGE), itemDefinition.getMaxDamage()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(FragGrenadeDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.FRAG_GRENADE_MAX_DAMAGE, new NBTTagDouble(itemDefinition.getMaxDamage()));
        return nbtMap;
    }

}
