package dev.matswuuu.scp.item.menu.payload;

import dev.matswuuu.scp.item.ItemGroup;
import lombok.Value;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

@Value
public class ItemSelectMenuOpenPayload {

    Map<ItemGroup, List<ItemStack>> itemMap;

}
