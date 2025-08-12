package dev.matswuuu.scp.game.map.item.holder.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

@JsonPayload
@Value
public class ItemHolderRemovePayload {

    Vector pos;

}
