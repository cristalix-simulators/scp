package dev.matswuuu.scp.lobby.plugin.item.data.consumable;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class ConsumingItem {

    UUID playerId;
    ItemStack itemStack;
    long activationTime;
    long removeTime;

    public ConsumingItem(UUID playerId, ItemStack itemStack, long activationTime) {
        this.playerId = playerId;
        this.itemStack = itemStack;
        this.activationTime = activationTime;
        this.removeTime = activationTime + NBTUtils.getLong(itemStack, ItemNBT.CONSUMABLE_ACTION_DURATION);
    }

}
