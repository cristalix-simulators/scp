package dev.matswuuu.scp.item.menu.payload;

import dev.matswuuu.scp.item.ItemGroup;
import dev.xdark.clientapi.item.ItemStack;
import lombok.Value;

import java.util.List;
import java.util.Map;

@Value
public class ItemSelectMenuOpenPayload {

    Map<ItemGroup, List<ItemStack>> itemMap;

}
