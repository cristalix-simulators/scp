package dev.matswuuu.scp.plugin.item.provider.weapon.gun;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.configuration.weapon.gun.AbstractGunDefinition;
import dev.matswuuu.scp.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.plugin.util.FormatUtil;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.*;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class AbstractGunNbtProvider<T extends AbstractGunDefinition>
        extends ItemNbtProvider<T> {

    @Override
    public List<String> getLore(T itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_RECHARGE_DURATION), formatDuration(itemDefinition.getRechargeDuration())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_SHOOT_COOLDOWN), formatDuration(itemDefinition.getShootCooldown())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.MAX_DISTANCE), FormatUtil.format(itemDefinition.getMaxDistance())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_BULLETS_CAPACITY), itemDefinition.getBulletsCapacity()));

        var bulletLocalizedName = String.format(I18nPattern.ITEM_LOCALIZED_NAME, itemDefinition.getBulletType());
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_BULLET_TYPE), bulletLocalizedName));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(T itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.TYPE, new NBTTagString(ItemNBT.GUN_TYPE));
        nbtMap.put(ItemNBT.GUN_RECHARGE_DURATION, new NBTTagLong(itemDefinition.getRechargeDuration().toMillis()));
        nbtMap.put(ItemNBT.GUN_SHOOT_COOLDOWN, new NBTTagLong(itemDefinition.getShootCooldown().toMillis()));
        nbtMap.put(ItemNBT.MAX_DISTANCE, new NBTTagDouble(itemDefinition.getMaxDistance()));
        nbtMap.put(ItemNBT.GUN_BULLETS_CAPACITY, new NBTTagInt(itemDefinition.getBulletsCapacity()));
        nbtMap.put(ItemNBT.GUN_BULLET_TYPE, new NBTTagString(itemDefinition.getBulletType()));
        nbtMap.put(ItemNBT.GUN_BULLET_RADIUS, new NBTTagDouble(itemDefinition.getBulletRadius()));
        nbtMap.put(ItemNBT.GUN_BULLETS, new NBTTagDouble(itemDefinition.getBulletsCapacity()));
        return nbtMap;
    }

}
