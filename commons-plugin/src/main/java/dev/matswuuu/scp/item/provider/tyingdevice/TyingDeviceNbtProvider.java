package dev.matswuuu.scp.item.provider.tyingdevice;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.config.ItemDefinition;
import dev.matswuuu.scp.item.config.tyingdevice.TyingDeviceDefinition;
import dev.matswuuu.scp.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.FormatUtil;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import net.minecraft.server.v1_12_R1.*;
import ru.cristalix.core.i18n.I18n;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
        return nbtMap;
    }

}
