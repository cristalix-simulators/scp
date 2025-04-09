package dev.matswuuu.scp.lobby.plugin.item.provider.weapon.gun;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.gun.AbstractGunDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.gun.ShotgunDefinition;
import dev.matswuuu.scp.lobby.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagInt;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class ShotgunNbtProvider extends AbstractGunNbtProvider<ShotgunDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof ShotgunDefinition;
    }

    @Override
    public List<String> getLore(ShotgunDefinition itemDefinition) {
        var lore = super.getLore(itemDefinition);
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.SHOTGUN_MAX_DAMAGE), itemDefinition.getMaxDamage()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(ShotgunDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.SHOTGUN_MAX_DAMAGE, new NBTTagInt(itemDefinition.getMaxDamage()));
        return nbtMap;
    }

}
