package dev.matswuuu.scp.plugin.item.listener.weapon.grenade;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.service.weapon.grenade.GrenadeService;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.stereotype.Component;

@Component
public class ItemMergeGrenadeEventListener
        implements BukkitEventListener<ItemMergeEvent> {

    @Override
    public void onEvent(ItemMergeEvent event) {
        var itemStack = event.getEntity().getItemStack();
        var cancelled = NBTUtils.hasKey(itemStack, ItemNBT.TYPE) &&
                NBTUtils.getString(itemStack, ItemNBT.TYPE).equals(ItemNBT.GRENADE_TYPE);
        event.setCancelled(cancelled);
    }

}
