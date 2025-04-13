package dev.matswuuu.scp.lobby.plugin.item.provider;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import dev.matswuuu.sprukkit.util.TimeFormatter;
import net.minecraft.server.v1_12_R1.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class ItemNbtProvider<T extends ItemDefinition> {

    protected String formatDuration(Duration duration) {
        return TimeFormatter.ofMilliseconds(duration.toMillis())
                .with(TimeFormatter.TimeField.SECOND)
                .with(TimeFormatter.TimeField.MILLISECOND)
                .get();
    }

    abstract public boolean match(ItemDefinition itemDefinition);

    abstract public List<String> getLore(T itemDefinition);

    public Map<String, NBTBase> getNbt(T itemDefinition) {
        var nbtMap = new HashMap<String, NBTBase>();
        nbtMap.put(ItemNBT.NAME, new NBTTagString(itemDefinition.getName()));
        return nbtMap;
    }

    public NBTTagCompound getNbtTag(T itemDefinition) {
        var nbt = getNbt(itemDefinition);
        var tag = new NBTTagCompound();
        tag.setString("scp", itemDefinition.getName());
        for (var e : nbt.entrySet()) {
            tag.set(e.getKey(), e.getValue());
        }
        return tag;
    }

}
