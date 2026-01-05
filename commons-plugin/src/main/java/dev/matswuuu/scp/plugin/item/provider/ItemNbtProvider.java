package dev.matswuuu.scp.plugin.item.provider;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Material;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class ItemNbtProvider<T extends ItemDefinition> {

    protected static String formatDuration(Duration duration) {
        return TimeFormatter.ofMilliseconds(duration.toMillis())
                .with(TimeFormatter.TimeField.MINUTE)
                .with(TimeFormatter.TimeField.SECOND)
                .with(TimeFormatter.TimeField.MILLISECOND)
                .get();
    }

    abstract public boolean match(ItemDefinition itemDefinition);

    abstract public List<String> getLore(T itemDefinition);

    public Material getMaterial(T itemDefinition) {
        return Material.CLAY_BALL;
    }

    public String getLocalizedName(T itemDefinition) {
        var localizedName = itemDefinition.getLocalizedName();
        if (localizedName != null && !localizedName.isBlank()) {
            return localizedName;
        }

        var itemName = itemDefinition.getName();
        return I18nPattern.ITEM_LOCALIZED_NAME.formatted(itemName);
    }

    public String getTexture(T itemDefinition) {
        return itemDefinition.getName();
    }

    public Map<String, NBTBase> getNbt(T itemDefinition) {
        var nbtMap = new HashMap<String, NBTBase>();
        nbtMap.put(SCPNBT.GAME, new NBTTagByte((byte) 1));
        nbtMap.put(SCPNBT.NAME, new NBTTagString(itemDefinition.getName()));
        nbtMap.put(SCPNBT.CAN_BE_DROPPED, new NBTTagByte((byte) (itemDefinition.isCanBeDropped() ? 1 : 0)));
        return nbtMap;
    }

    public NBTTagCompound getNbtTag(T itemDefinition) {
        var nbt = getNbt(itemDefinition);
        var tag = new NBTTagCompound();
        tag.setString(SCPNBT.TEXTURE_KEY, getTexture(itemDefinition));
        for (var e : nbt.entrySet()) {
            tag.set(e.getKey(), e.getValue());
        }
        return tag;
    }

}
