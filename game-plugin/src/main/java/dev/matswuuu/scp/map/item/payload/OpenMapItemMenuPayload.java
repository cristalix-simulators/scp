package dev.matswuuu.scp.map.item.payload;

import lombok.Value;
import org.bukkit.inventory.ItemStack;

import java.util.List;

@Value
public class OpenMapItemMenuPayload {

    List<MapItem> items;

    @Value
    public static class MapItem {

        ItemStack itemStack;
        int amount;
        String zone;
        String schemeId;
        double probability;

    }

}
