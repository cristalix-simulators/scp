package dev.matswuuu.scp.game.map.scp914.listener;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import org.bukkit.event.entity.ItemMergeEvent;
import org.springframework.stereotype.Component;

@Component
public class ItemMergeSCP914EventListener
        implements BukkitEventListener<ItemMergeEvent> {

    @Override
    public void onEvent(ItemMergeEvent event) {
        var item = event.getEntity();
        if (NBTUtils.hasKey(item, SCPNBT.SCP_914_PLAYER)) {
            event.setCancelled(true);
        }
    }

}
