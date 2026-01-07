package dev.matswuuu.scp.map.item.holder.payload;

import dev.matswuuu.scp.map.item.holder.ItemHolderData;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.Set;

@JsonPayload
@Value
public class ItemHolderSpawnPayload {

    Set<ItemHolderData> holders;

}
