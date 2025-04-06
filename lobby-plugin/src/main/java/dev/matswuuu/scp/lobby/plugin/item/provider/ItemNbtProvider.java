package dev.matswuuu.scp.lobby.plugin.item.provider;

import dev.matswuuu.scp.item.VItem;
import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import net.minecraft.server.v1_12_R1.NBTBase;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import ru.cristalix.core.nbt.*;

import java.util.List;
import java.util.Map;

public interface ItemNbtProvider<T extends ItemDefinition> {

    boolean match(ItemDefinition itemDefinition);

    List<String> getLore(T itemDefinition);

    Map<String, NBTBase> getNbt(T itemDefinition);

    default NBTTagCompound getNbtTag(T itemDefinition) {
        var nbt = getNbt(itemDefinition);
        var tag = new NBTTagCompound();
        tag.setString("scp", itemDefinition.getName());
        for (var e : nbt.entrySet()) {
            tag.set(e.getKey(), e.getValue());
        }
        return tag;
    }

}
