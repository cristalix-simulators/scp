package dev.matswuuu.scp.plugin.util;

import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@UtilityClass
public class HudUtil {

    public void useItem(Player player, ItemStack itemStack,
                        String text, long usageDuration) {
        var itemNbt = NBTUtils.getString(itemStack, "scp");
        useItem(player, itemNbt, text, usageDuration);
    }

    public void useItem(Player player, String nbt,
                        String text, long usageDuration) {
        ModTransferManager.get().send(SCPChannel.ITEM_USE, player, nbt, text, usageDuration);
    }

    public void remove(Player player, String nbt) {
        ModTransferManager.get().send(SCPChannel.ITEM_REMOVE, player, nbt);
    }

}
