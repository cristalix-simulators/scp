package dev.matswuuu.scp.game.map.item.holder;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public record ItemHolderData(Vector pos,
                             ItemStack itemStack,
                             int amount) {

}
