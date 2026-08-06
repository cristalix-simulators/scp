package dev.matswuuu.scp.map.item.holder.payload;

import dev.matswuuu.scp.map.item.holder.ItemHolderData;
import lombok.Value;

import java.util.Set;

@Value
public class ItemHolderSpawnPayload {

    Set<ItemHolderData> holders;

}
