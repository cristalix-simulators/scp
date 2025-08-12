package dev.matswuuu.scp.plugin.item.listener.weapon.grenade;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import org.bukkit.event.entity.ItemMergeEvent;
import org.springframework.stereotype.Component;

@Component
public class ItemMergeGrenadeEventListener
        implements BukkitEventListener<ItemMergeEvent> {

    @Override
    public void onEvent(ItemMergeEvent event) {
        var itemStack = event.getEntity().getItemStack();
        var cancelled = NBTUtils.hasKey(itemStack, SCPNBT.TYPE) &&
                NBTUtils.getString(itemStack, SCPNBT.TYPE).equals(SCPNBT.GRENADE_TYPE);
        event.setCancelled(cancelled);
    }

}
