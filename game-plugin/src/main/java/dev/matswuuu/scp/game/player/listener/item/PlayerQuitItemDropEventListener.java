package dev.matswuuu.scp.game.player.listener.item;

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

    private void dropItem(Player player, ItemStack itemStack) {
        var location = player.getLocation();
        var world = WorldUtil.getNMSWorld(location);
        var entity = new EntityItem(world,
                location.getX(), location.getY(), location.getZ(), CraftItemStack.asNMSCopy(itemStack));
        entity.pickupDelay = 10;
        var drop = new CraftItem(world.getServer(), entity);

        var dropEvent = new PlayerDropItemEvent(player, drop);
        dropEvent.callEvent();

        if (!dropEvent.isCancelled()) {
            world.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
        }
    }

    @Override
    public void onEvent(PlayerQuitEvent event) {
        var player = event.getPlayer();
        var playerInventory = player.getInventory();

        for (var armor : playerInventory.getArmorContents()) {
            dropItem(player, armor);
        }
        for (var item : playerInventory.getContents()) {
            dropItem(player, item);
        }
    }

}
