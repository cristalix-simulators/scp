package dev.matswuuu.scp.game.player.listener.item;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerDeathItemDropEventListener implements BukkitEventListener<PlayerDeathEvent> {

    @Override
    public void onEvent(PlayerDeathEvent event) {
        event.getDrops().removeIf(itemStack -> !NBTUtils.getBoolean(itemStack, ItemNBT.CAN_BE_DROPPED));
    }

}
