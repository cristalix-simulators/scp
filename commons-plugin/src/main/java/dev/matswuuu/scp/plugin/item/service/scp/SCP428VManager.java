package dev.matswuuu.scp.plugin.item.service.scp;

import dev.matswuuu.scp.plugin.player.SCPPlayer;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Component;

public interface SCP428VManager {

    void travel(SCPPlayer scpPlayer, ItemStack itemStack);

}
