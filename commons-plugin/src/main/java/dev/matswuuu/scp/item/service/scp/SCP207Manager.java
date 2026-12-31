package dev.matswuuu.scp.item.service.scp;

import dev.matswuuu.scp.player.SCPPlayer;
import org.bukkit.inventory.ItemStack;

public interface SCP207Manager {

    void addEffect(SCPPlayer scpPlayer, ItemStack itemStack);

    void removeEffect(SCPPlayer scpPlayer);

}
