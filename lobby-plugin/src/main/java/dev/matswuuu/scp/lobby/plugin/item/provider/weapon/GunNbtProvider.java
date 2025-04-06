package dev.matswuuu.scp.lobby.plugin.item.provider.weapon;

import dev.matswuuu.scp.item.VItem;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.GunDefinition;
import dev.matswuuu.scp.lobby.plugin.item.provider.ItemNbtProvider;
import dev.matswuuu.scp.item.Gun;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagInt;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.springframework.stereotype.Component;
import ru.cristalix.core.nbt.v1_12_R1.NbtString;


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
                I18n.of(String.format(I18nPattern.ITEM_LORE, Gun.BULLETS_CAPACITY), itemDefinition.getBulletsCapacity()),
                I18n.of(String.format(I18nPattern.ITEM_LORE, Gun.DAMAGE), itemDefinition.getDamage()),
                I18n.of(String.format(I18nPattern.ITEM_LORE, Gun.RECHARGE_DURATION), rechargeDuration),
                I18n.of(String.format(I18nPattern.ITEM_LORE, Gun.SHOOT_COOLDOWN), shootCooldown)
        );
    }

    @Override
    public Map<String, NBTBase> getNbt(GunDefinition itemDefinition) {
        return Map.of(
//                VItem.ID, NbtString.nbt(item.getId()),
                VItem.NAME, new NBTTagString(itemDefinition.getName()),
                VItem.TYPE, new NBTTagString(Gun.TYPE),
                Gun.BULLETS_CAPACITY, new NBTTagInt(itemDefinition.getBulletsCapacity()),
                Gun.RECHARGE_DURATION, new NBTTagLong(itemDefinition.getRechargeDuration().toMillis()),
                Gun.SHOOT_COOLDOWN, new NBTTagLong(itemDefinition.getShootCooldown().toMillis())
//                Gun.BULLETS, NbtInt.nbt(item.getBullets())
        );
    }

}
