package dev.matswuuu.scp.item.listener;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.util.NBTUtils;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;

public class ItemOwnerListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPickup(PlayerPickupItemEvent event) {
        if (event.isCancelled()) return;

        var itemStack = event.getItem().getItemStack();
        NBTUtils.removeKey(itemStack, SCPNBT.DROPPED_OWNER);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        var playerId = event.getPlayer().getUniqueId();
        var item = event.getItemDrop();
        NBTUtils.setUUID(item, SCPNBT.DROPPED_OWNER, playerId);
        NBTUtils.setUUID(item.getItemStack(), SCPNBT.DROPPED_OWNER, playerId);
    }

}
