package dev.matswuuu.scp.plugin.item.menu.payload;

import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

@JsonPayload
@Value
public class ItemSelectMenuOpenPayload {

    Map<ItemGroup, List<ItemStack>> itemMap;

}
