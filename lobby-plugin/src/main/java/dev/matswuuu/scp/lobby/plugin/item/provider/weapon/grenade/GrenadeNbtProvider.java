package dev.matswuuu.scp.lobby.plugin.item.provider.weapon.grenade;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.item.VItem;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.grenade.GrenadeDefinition;
import dev.matswuuu.scp.lobby.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.lobby.plugin.util.FormatUtil;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import net.minecraft.server.v1_12_R1.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class GrenadeNbtProvider<T extends GrenadeDefinition> implements ItemNbtProvider<T> {

    @Override
    public List<String> getLore(T itemDefinition) {
        var explosionTime = TimeFormatter.ofMilliseconds(itemDefinition.getExplosionTime())
                .with(TimeFormatter.TimeField.SECOND)
                .with(TimeFormatter.TimeField.MILLISECOND)
                .get();

        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GRENADE_RADIUS), FormatUtil.format(itemDefinition.getRadius())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GRENADE_EXPLOSION_TIME), explosionTime));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(T itemDefinition) {
        var nbtMap = new HashMap<String, NBTBase>();
        nbtMap.put(ItemNBT.NAME, new NBTTagString(itemDefinition.getName()));
        nbtMap.put(ItemNBT.TYPE, new NBTTagString(ItemNBT.GRENADE_TYPE));
        nbtMap.put(ItemNBT.GRENADE_RADIUS, new NBTTagDouble(itemDefinition.getRadius()));
        nbtMap.put(ItemNBT.GRENADE_EXPLOSION_PARTICLE, new NBTTagString(itemDefinition.getExplosionParticle().name()));
        nbtMap.put(ItemNBT.GRENADE_PARTICLE_COUNT, new NBTTagInt(itemDefinition.getParticleCount()));
        nbtMap.put(ItemNBT.GRENADE_EXPLOSION_TIME, new NBTTagLong(itemDefinition.getExplosionTime()));
        nbtMap.put(ItemNBT.GRENADE_SPEED_MULTIPLIER, new NBTTagDouble(itemDefinition.getSpeedMultiplier()));
        return nbtMap;
    }

}
