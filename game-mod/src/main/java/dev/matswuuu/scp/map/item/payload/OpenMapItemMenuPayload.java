package dev.matswuuu.scp.map.item.payload;

import dev.xdark.clientapi.item.ItemStack;
import lombok.Value;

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
