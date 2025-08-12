package dev.matswuuu.scp.plugin.item.listener;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerDropItemOwnerNBTEventListener
        implements BukkitEventListener<PlayerDropItemEvent> {

    @Override
    public void onEvent(PlayerDropItemEvent event) {
        var playerId = event.getPlayer().getUniqueId();
        var item = event.getItemDrop();
        NBTUtils.setUUID(item, SCPNBT.DROPPED_OWNER, playerId);
        NBTUtils.setUUID(item.getItemStack(), SCPNBT.DROPPED_OWNER, playerId);
    }

}
