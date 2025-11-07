package dev.matswuuu.scp.plugin.item.provider.tyingdevice;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.tyingdevice.TyingDeviceDefinition;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.plugin.util.FormatUtil;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class TyingDeviceNbtProvider extends ItemNbtProvider<TyingDeviceDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof TyingDeviceDefinition;
    }

    @Override
    public List<String> getLore(TyingDeviceDefinition itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.TYING_DURATION), formatDuration(itemDefinition.getLinkDuration())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.MAX_DISTANCE), FormatUtil.format(itemDefinition.getMaxDistance())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.TIED_SLOWNESS), (int) (itemDefinition.getSlowness() * 100)));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(TyingDeviceDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.TYPE, new NBTTagString(SCPNBT.TYING_DEVICE_TYPE));
        nbtMap.put(SCPNBT.TYING_DURATION, new NBTTagLong(itemDefinition.getLinkDuration().toMillis()));
        nbtMap.put(SCPNBT.MAX_DISTANCE, new NBTTagInt(itemDefinition.getMaxDistance()));
        nbtMap.put(SCPNBT.TIED_SLOWNESS, new NBTTagFloat(itemDefinition.getSlowness()));
        nbtMap.put(SCPNBT.TYABLE_ROLES, new NBTTagList(itemDefinition.getTieableRoles()));
        return nbtMap;
    }

}
