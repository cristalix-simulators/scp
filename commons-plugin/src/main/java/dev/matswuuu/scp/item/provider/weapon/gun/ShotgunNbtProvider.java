package dev.matswuuu.scp.item.provider.weapon.gun;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.config.ItemDefinition;
import dev.matswuuu.scp.item.config.weapon.gun.ShotgunDefinition;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import ru.cristalix.core.i18n.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagInt;

import java.util.List;
import java.util.Map;

public class ShotgunNbtProvider extends AbstractGunNbtProvider<ShotgunDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof ShotgunDefinition;
    }

    @Override
    public List<String> getLore(ShotgunDefinition itemDefinition) {
        var lore = super.getLore(itemDefinition);
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.SHOTGUN_MAX_DAMAGE), itemDefinition.getMaxDamage()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(ShotgunDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.SHOTGUN_MAX_DAMAGE, new NBTTagInt(itemDefinition.getMaxDamage()));
        return nbtMap;
    }

}
