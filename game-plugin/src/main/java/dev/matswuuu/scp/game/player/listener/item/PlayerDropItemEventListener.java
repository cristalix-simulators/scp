package dev.matswuuu.scp.game.player.listener.item;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerDropItemEventListener implements BukkitEventListener<PlayerDropItemEvent> {

    @Override
    public void onEvent(PlayerDropItemEvent event) {
        var itemStack = event.getItemDrop().getItemStack();
        if (!NBTUtils.getBoolean(itemStack, ItemNBT.CAN_BE_DROPPED)) {
            event.setCancelled(true);
        }
    }

}
