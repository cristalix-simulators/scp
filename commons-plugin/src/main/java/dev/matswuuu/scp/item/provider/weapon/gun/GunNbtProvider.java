package dev.matswuuu.scp.item.provider.weapon.gun;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.config.ItemDefinition;
import dev.matswuuu.scp.item.config.weapon.gun.GunDefinition;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.apache.commons.lang3.StringUtils;
import ru.cristalix.core.i18n.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagInt;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GunNbtProvider extends AbstractGunNbtProvider<GunDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof GunDefinition;
    }

    @Override
    public List<String> getLore(GunDefinition itemDefinition) {
        var lore = super.getLore(itemDefinition);
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.GUN_DAMAGE), itemDefinition.getDamage()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(GunDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.ANTI_STACK, new NBTTagString(UUID.randomUUID().toString()));
        nbtMap.put(SCPNBT.GUN_DAMAGE, new NBTTagInt(itemDefinition.getDamage()));
        return nbtMap;
    }

}
