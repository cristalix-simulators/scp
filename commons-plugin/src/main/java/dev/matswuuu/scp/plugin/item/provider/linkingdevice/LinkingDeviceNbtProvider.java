package dev.matswuuu.scp.plugin.item.provider.linkingdevice;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.linkingdevice.LinkingDeviceDefinition;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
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
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.CARD_ACCESS_LEVEL), itemDefinition.getAccessLevel()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(LinkingDeviceDefinition itemDefinition) {
        return super.getNbt(itemDefinition);
    }

}
