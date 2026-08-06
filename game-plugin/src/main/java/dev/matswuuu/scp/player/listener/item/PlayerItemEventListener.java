package dev.matswuuu.scp.player.listener.item;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.util.NBTUtils;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerItemEventListener implements Listener {

    @EventHandler
    public void on(PlayerAttemptPickupItemEvent event) {
        var scpPlayer = event.getPlayer().<SCPSessionPlayer>getBungeePlayer();
        if (!scpPlayer.getRole().isCanPickupItems()) {
            event.setCancelled(true);
        }
        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void on(PlayerDeathEvent event) {
        event.getDrops().removeIf(itemStack -> !NBTUtils.getBoolean(itemStack, SCPNBT.CAN_BE_DROPPED));
    }

    @EventHandler
    public void on(PlayerDropItemEvent event) {
        var itemStack = event.getItemDrop().getItemStack();
        if (!NBTUtils.getBoolean(itemStack, SCPNBT.CAN_BE_DROPPED)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void on(PlayerQuitEvent event) {
        GameUtil.dropItems(event.getPlayer());
    }

}
