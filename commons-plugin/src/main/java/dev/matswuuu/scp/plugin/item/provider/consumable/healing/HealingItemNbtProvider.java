package dev.matswuuu.scp.plugin.item.provider.consumable.healing;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.consumable.HealingItemDefinition;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class HealingItemNbtProvider extends ConsumableItemNbtProvider<HealingItemDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof HealingItemDefinition;
    }

    @Override
    public List<String> getLore(HealingItemDefinition itemDefinition) {
        var lore = super.getLore(itemDefinition);
        var health = itemDefinition.getHealthRegeneration();
        var stamina = itemDefinition.getStaminaRegeneration();

        if (health > 0) lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.HEALING_HEALTH_REGENERATION), health));
        if (stamina > 0) lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.HEALING_STAMINA_REGENERATION), stamina));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(HealingItemDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.TYPE, new NBTTagString(ItemNBT.HEALING_TYPE));
        nbtMap.put(ItemNBT.HEALING_HEALTH_REGENERATION, new NBTTagInt(itemDefinition.getHealthRegeneration()));
        nbtMap.put(ItemNBT.HEALING_STAMINA_REGENERATION, new NBTTagDouble(itemDefinition.getStaminaRegeneration()));
        return nbtMap;
    }

}
