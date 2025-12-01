package dev.matswuuu.scp.plugin.item.service.scp;

import dev.matswuuu.scp.plugin.player.SCPPlayer;
import org.bukkit.inventory.ItemStack;

public interface SCP207Manager {

    void addEffect(SCPPlayer scpPlayer, ItemStack itemStack);

    void removeEffect(SCPPlayer scpPlayer);

}
