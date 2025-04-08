package dev.matswuuu.scp.lobby.plugin.item.provider.weapon;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.item.VItem;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.GunDefinition;
import dev.matswuuu.scp.lobby.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagInt;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.springframework.stereotype.Component;


import java.util.List;
import java.util.Map;

@Component
public class GunNbtProvider implements ItemNbtProvider<GunDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof GunDefinition;
    }

    @Override
    public List<String> getLore(GunDefinition itemDefinition) {
        var rechargeDuration = TimeFormatter.ofMilliseconds(itemDefinition.getRechargeDuration().toMillis())
                .with(TimeFormatter.TimeField.SECOND)
                .with(TimeFormatter.TimeField.MILLISECOND)
                .get();
        var shootCooldown = TimeFormatter.ofMilliseconds(itemDefinition.getShootCooldown().toMillis())
                .with(TimeFormatter.TimeField.SECOND)
                .with(TimeFormatter.TimeField.MILLISECOND)
                .get();

        return List.of(
                I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_BULLETS_CAPACITY), itemDefinition.getBulletsCapacity()),
                I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_DAMAGE), itemDefinition.getDamage()),
                I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_RECHARGE_DURATION), rechargeDuration),
                I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_SHOOT_COOLDOWN), shootCooldown)
        );
    }

    @Override
    public Map<String, NBTBase> getNbt(GunDefinition itemDefinition) {
        return Map.of(
//                VItem.ID, NbtString.nbt(item.getId()),
                ItemNBT.NAME, new NBTTagString(itemDefinition.getName()),
                ItemNBT.TYPE, new NBTTagString(ItemNBT.GUN_TYPE),
                ItemNBT.GUN_BULLETS_CAPACITY, new NBTTagInt(itemDefinition.getBulletsCapacity()),
                ItemNBT.GUN_RECHARGE_DURATION, new NBTTagLong(itemDefinition.getRechargeDuration().toMillis()),
                ItemNBT.GUN_SHOOT_COOLDOWN, new NBTTagLong(itemDefinition.getShootCooldown().toMillis())
//                ItemNBT.GUN_BULLETS, NbtInt.nbt(item.getBullets())
        );
    }

}
