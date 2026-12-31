package dev.matswuuu.scp.item.provider.weapon.grenade;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.config.ItemDefinition;
import dev.matswuuu.scp.item.config.weapon.grenade.FragGrenadeDefinition;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import ru.cristalix.core.i18n.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagDouble;

import java.util.List;
import java.util.Map;

public class FragGrenadeNbtProvider extends GrenadeNbtProvider<FragGrenadeDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof FragGrenadeDefinition;
    }

    @Override
    public List<String> getLore(FragGrenadeDefinition itemDefinition) {
        var lore = super.getLore(itemDefinition);
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.FRAG_GRENADE_MAX_DAMAGE), itemDefinition.getMaxDamage()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(FragGrenadeDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.FRAG_GRENADE_MAX_DAMAGE, new NBTTagDouble(itemDefinition.getMaxDamage()));
        return nbtMap;
    }

}
