package dev.matswuuu.scp.lobby.plugin.item.provider.weapon.gun;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.gun.AbstractGunDefinition;
import dev.matswuuu.scp.lobby.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.lobby.plugin.util.FormatUtil;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import net.minecraft.server.v1_12_R1.*;
import org.springframework.stereotype.Component;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class AbstractGunNbtProvider<T extends AbstractGunDefinition>
        extends ItemNbtProvider<T> {

    @Override
    public List<String> getLore(T itemDefinition) {
        var rechargeDuration = TimeFormatter.ofMilliseconds(itemDefinition.getRechargeDuration().toMillis())
                .with(TimeFormatter.TimeField.SECOND)
                .with(TimeFormatter.TimeField.MILLISECOND)
                .get();
        var shootCooldown = TimeFormatter.ofMilliseconds(itemDefinition.getShootCooldown().toMillis())
                .with(TimeFormatter.TimeField.SECOND)
                .with(TimeFormatter.TimeField.MILLISECOND)
                .get();

        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_BULLETS_CAPACITY), itemDefinition.getBulletsCapacity()));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_RECHARGE_DURATION), rechargeDuration));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_SHOOT_COOLDOWN), shootCooldown));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_MAX_DISTANCE), FormatUtil.format(itemDefinition.getMaxDistance())));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(T itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.TYPE, new NBTTagString(ItemNBT.GUN_TYPE));
        nbtMap.put(ItemNBT.GUN_BULLETS_CAPACITY, new NBTTagInt(itemDefinition.getBulletsCapacity()));
        nbtMap.put(ItemNBT.GUN_RECHARGE_DURATION, new NBTTagLong(itemDefinition.getRechargeDuration().toMillis()));
        nbtMap.put(ItemNBT.GUN_SHOOT_COOLDOWN, new NBTTagLong(itemDefinition.getShootCooldown().toMillis()));
        nbtMap.put(ItemNBT.GUN_MAX_DISTANCE, new NBTTagDouble(itemDefinition.getMaxDistance()));
        nbtMap.put(ItemNBT.GUN_BULLETS, new NBTTagDouble(itemDefinition.getBulletsCapacity()));
        return nbtMap;
    }

}
