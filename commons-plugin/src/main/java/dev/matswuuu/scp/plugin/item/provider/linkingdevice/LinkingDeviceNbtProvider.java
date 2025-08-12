package dev.matswuuu.scp.plugin.item.provider.linkingdevice;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.linkingdevice.LinkingDeviceDefinition;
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
public class LinkingDeviceNbtProvider extends ItemNbtProvider<LinkingDeviceDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof LinkingDeviceDefinition;
    }

    @Override
    public List<String> getLore(LinkingDeviceDefinition itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.LINKING_DURATION), formatDuration(itemDefinition.getLinkDuration())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.MAX_DISTANCE), FormatUtil.format(itemDefinition.getMaxDistance())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.LINKING_TARGET_SLOWNESS), (int) (itemDefinition.getTargetSlowness() * 100)));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(LinkingDeviceDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.TYPE, new NBTTagString(SCPNBT.LINKING_DEVICE_TYPE));
        nbtMap.put(SCPNBT.LINKING_DURATION, new NBTTagLong(itemDefinition.getLinkDuration().toMillis()));
        nbtMap.put(SCPNBT.MAX_DISTANCE, new NBTTagInt(itemDefinition.getMaxDistance()));
        nbtMap.put(SCPNBT.LINKING_TARGET_SLOWNESS, new NBTTagDouble(itemDefinition.getTargetSlowness()));
        return nbtMap;
    }

}
