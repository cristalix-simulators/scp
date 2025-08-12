package dev.matswuuu.scp.plugin.item.provider.weapon.grenade;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.configuration.weapon.grenade.GrenadeDefinition;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.plugin.util.FormatUtil;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class GrenadeNbtProvider<T extends GrenadeDefinition>
        extends ItemNbtProvider<T> {

    @Override
    public List<String> getLore(T itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.GRENADE_RADIUS), FormatUtil.format(itemDefinition.getRadius())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, SCPNBT.GRENADE_EXPLOSION_TIME), formatDuration(itemDefinition.getExplosionTime())));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(T itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(SCPNBT.TYPE, new NBTTagString(SCPNBT.GRENADE_TYPE));
        nbtMap.put(SCPNBT.GRENADE_RADIUS, new NBTTagDouble(itemDefinition.getRadius()));
        nbtMap.put(SCPNBT.GRENADE_EXPLOSION_PARTICLE, new NBTTagString(itemDefinition.getExplosionParticle().name()));
        nbtMap.put(SCPNBT.GRENADE_PARTICLE_COUNT, new NBTTagInt(itemDefinition.getParticleCount()));
        nbtMap.put(SCPNBT.GRENADE_EXPLOSION_TIME, new NBTTagLong(itemDefinition.getExplosionTime().toMillis()));
        nbtMap.put(SCPNBT.GRENADE_SPEED_MULTIPLIER, new NBTTagDouble(itemDefinition.getSpeedMultiplier()));
        return nbtMap;
    }

}
