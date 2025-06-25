package dev.matswuuu.scp.plugin.item.provider.weapon.gun;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.plugin.item.configuration.weapon.gun.MicroHIDDefinition;
import dev.matswuuu.scp.plugin.item.configuration.weapon.gun.ShotgunDefinition;
import dev.matswuuu.scp.plugin.util.FormatUtil;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagInt;
import net.minecraft.server.v1_12_R1.NBTTagLong;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class MicroHidNbtProvider extends AbstractGunNbtProvider<MicroHIDDefinition> {

    @Override
    public boolean match(ItemDefinition itemDefinition) {
        return itemDefinition instanceof MicroHIDDefinition;
    }

    @Override
    public List<String> getLore(MicroHIDDefinition itemDefinition) {
        var lore = new ArrayList<String>();
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_SHOOT_COOLDOWN), formatDuration(itemDefinition.getShootCooldown())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.MAX_DISTANCE), FormatUtil.format(itemDefinition.getMaxDistance())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_BULLETS_CAPACITY), itemDefinition.getBulletsCapacity()));

        var bulletLocalizedName = String.format(I18nPattern.ITEM_LOCALIZED_NAME, itemDefinition.getBulletType());
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.GUN_BULLET_TYPE), bulletLocalizedName));

        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.MICRO_HID_PREPARING_TIME), formatDuration(itemDefinition.getPreparingTime())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.MICRO_HID_SHOOTING_TIME), formatDuration(itemDefinition.getShootingTime())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.MICRO_HID_STOPPING_TIME), formatDuration(itemDefinition.getStoppingTime())));
        lore.add(I18n.of(String.format(I18nPattern.ITEM_LORE, ItemNBT.MICRO_HID_DAMAGE_REDUCTION), itemDefinition.getDamageReduction()));
        return lore;
    }

    @Override
    public Map<String, NBTBase> getNbt(MicroHIDDefinition itemDefinition) {
        var nbtMap = super.getNbt(itemDefinition);
        nbtMap.put(ItemNBT.TYPE, new NBTTagString(ItemNBT.MICRO_HID_TYPE));
        nbtMap.put(ItemNBT.GUN_DAMAGE, new NBTTagInt(itemDefinition.getDamage()));
        nbtMap.put(ItemNBT.MICRO_HID_PREPARING_TIME, new NBTTagLong(itemDefinition.getPreparingTime().toMillis()));
        nbtMap.put(ItemNBT.MICRO_HID_SHOOTING_TIME, new NBTTagLong(itemDefinition.getShootingTime().toMillis()));
        nbtMap.put(ItemNBT.MICRO_HID_STOPPING_TIME, new NBTTagLong(itemDefinition.getStoppingTime().toMillis()));
        nbtMap.put(ItemNBT.MICRO_HID_DAMAGE_REDUCTION, new NBTTagInt(itemDefinition.getDamageReduction()));
        return nbtMap;
    }

}
