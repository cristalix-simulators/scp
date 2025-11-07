package dev.matswuuu.scp.game.player.listener.item;

import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.WorldUtil;
import net.minecraft.server.v1_12_R1.EntityItem;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftItem;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Component;

@Component
public class PlayerQuitItemDropEventListener
        implements BukkitEventListener<PlayerQuitEvent> {

    @Override
    public void onEvent(PlayerQuitEvent event) {
        var player = event.getPlayer();
        GameUtil.dropItems(player);
    }

}
