package dev.matswuuu.scp.plugin.item.provider.consumable.healing;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.consumable.HealingItemDefinition;
import dev.matswuuu.scp.plugin.player.PlayerState;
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
        var instantHealth = itemDefinition.getInstantHealthRegeneration();
        var instantStamina = itemDefinition.getInstantStaminaRegeneration();

        if (health > 0) {
            lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.HEALING_HEALTH_REGENERATION), health));
        }
        if (stamina > 0) {
            lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.HEALING_STAMINA_REGENERATION), (int) (stamina * 100)));
        }
        if (instantHealth > 0) {
            lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.HEALING_INSTANT_HEALTH_REGENERATION), instantHealth));
        }
        if (instantStamina > 0) {
            lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.HEALING_INSTANT_STAMINA_REGENERATION), (int) (instantStamina * 100)));
        }

        var removeEffects = itemDefinition.getRemoveEffects().stream()
                .map(PlayerState::getLocalizedName)
                .toArray(Object[]::new);
        if (removeEffects.length > 0) lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.HEALING_REMOVE_EFFECTS), removeEffects));

        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(HealingItemDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.TYPE, new NBTTagString(SCPNBT.HEALING_TYPE));
        nbtMap.put(SCPNBT.HEALING_HEALTH_REGENERATION, new NBTTagInt(itemDefinition.getHealthRegeneration()));
        nbtMap.put(SCPNBT.HEALING_STAMINA_REGENERATION, new NBTTagDouble(itemDefinition.getStaminaRegeneration()));
        nbtMap.put(SCPNBT.HEALING_INSTANT_HEALTH_REGENERATION, new NBTTagInt(itemDefinition.getInstantHealthRegeneration()));
        nbtMap.put(SCPNBT.HEALING_INSTANT_STAMINA_REGENERATION, new NBTTagDouble(itemDefinition.getInstantStaminaRegeneration()));
        var effects = itemDefinition.getRemoveEffects().stream()
                .map(Enum::name)
                .toList();
        nbtMap.put(SCPNBT.HEALING_REMOVE_EFFECTS, new NBTTagList(effects));
        return nbtMap;
    }

}
