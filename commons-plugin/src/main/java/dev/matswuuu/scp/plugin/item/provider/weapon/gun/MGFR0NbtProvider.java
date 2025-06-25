package dev.matswuuu.scp.plugin.item.provider.weapon.gun;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.weapon.gun.MGFR0Definition;
import dev.matswuuu.scp.plugin.item.configuration.weapon.gun.ShotgunDefinition;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagInt;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class MGFR0NbtProvider extends AbstractGunNbtProvider<MGFR0Definition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof MGFR0Definition;
    }

    @Override
    public List<String> getLore(MGFR0Definition itemDefinition) {
        var lore = super.getLore(itemDefinition);
        var roleDamage = itemDefinition.getRoleDamage();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.MG_FR_0_MTF_DAMAGE), roleDamage.get(GameClass.MTF)));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.MG_FR_0_CHAOS_DAMAGE), roleDamage.get(GameClass.CHAOS)));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.MG_FR_0_SCP_DAMAGE), roleDamage.get(GameClass.SCP)));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(MGFR0Definition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        var roleDamage = itemDefinition.getRoleDamage();
        nbtMap.put(ItemNBT.MG_FR_0_MTF_DAMAGE, new NBTTagInt(roleDamage.get(GameClass.MTF)));
        nbtMap.put(ItemNBT.MG_FR_0_CHAOS_DAMAGE, new NBTTagInt(roleDamage.get(GameClass.CHAOS)));
        nbtMap.put(ItemNBT.MG_FR_0_SCP_DAMAGE, new NBTTagInt(roleDamage.get(GameClass.SCP)));
        return nbtMap;
    }

}
