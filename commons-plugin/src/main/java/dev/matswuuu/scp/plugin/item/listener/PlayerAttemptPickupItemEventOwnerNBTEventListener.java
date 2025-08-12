package dev.matswuuu.scp.plugin.item.listener;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerAttemptPickupItemEventOwnerNBTEventListener
        implements BukkitEventListener<PlayerAttemptPickupItemEvent> {

    @Override
    public void onEvent(PlayerAttemptPickupItemEvent event) {
        var itemStack = event.getItem().getItemStack();
        NBTUtils.removeKey(itemStack, SCPNBT.DROPPED_OWNER);
    }

}
