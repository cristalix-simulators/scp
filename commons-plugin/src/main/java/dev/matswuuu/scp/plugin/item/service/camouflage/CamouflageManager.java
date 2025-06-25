package dev.matswuuu.scp.plugin.item.service.camouflage;

import dev.matswuuu.scp.plugin.player.SCPPlayer;
import org.bukkit.inventory.ItemStack;

public interface CamouflageManager {

    void open(SCPPlayer player, ItemStack itemStack);

    void enable(SCPPlayer scpPlayer, String role);

    void diable(SCPPlayer scpPlayer);

}
