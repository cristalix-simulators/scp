package dev.matswuuu.scp.lobby.plugin.item.provider.weapon.grenade;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.grenade.FlashGrenadeDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.grenade.FragGrenadeDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.grenade.GrenadeDefinition;
import dev.matswuuu.scp.lobby.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.*;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class FlashGrenadeNbtProvider extends GrenadeNbtProvider<FlashGrenadeDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof FlashGrenadeDefinition;
    }

    @Override
    public List<String> getLore(FlashGrenadeDefinition itemDefinition) {
        var lore = super.getLore(itemDefinition);
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.FLASH_GRENADE_FLASH_DURATION), itemDefinition.getFlashDuration()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(FlashGrenadeDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.FLASH_GRENADE_FLASH_DURATION, new NBTTagDouble(itemDefinition.getFlashDuration()));
        return nbtMap;
    }

}
