package dev.matswuuu.scp.plugin.util;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;

@UtilityClass
public class ItemUtil {

    public String getItemType(Player player) {
        var itemStack = player.getInventory().getItemInMainHand();
        return NBTUtils.getString(itemStack, ItemNBT.TYPE);
    }

}
