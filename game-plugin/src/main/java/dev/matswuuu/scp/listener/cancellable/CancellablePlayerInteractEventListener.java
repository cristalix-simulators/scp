package dev.matswuuu.scp.listener.cancellable;

import com.destroystokyo.paper.event.player.*;
import com.destroystokyo.paper.loottable.LootableInventoryReplenishEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import net.diamondden.api.event.PlayerFertilizePlantEvent;
import net.diamondden.api.event.PlayerSaveEvent;
import net.minecraft.server.v1_12_R1.INamableTileEntity;
import org.bukkit.GameMode;
import org.bukkit.block.FlowerPot;
import org.bukkit.block.Furnace;
import org.bukkit.craftbukkit.v1_12_R1.block.CraftBlockEntityState;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.*;
import org.bukkit.material.Lever;
import org.bukkit.material.Openable;
import org.bukkit.material.Redstone;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class CancellablePlayerInteractEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    @Override
    public void onEvent(PlayerInteractEvent event) {
        var player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) return;

        var block = event.getClickedBlock();
        if (block == null) return;

        var blockState = block.getState();
        if (blockState instanceof CraftBlockEntityState<?>) {
            event.setCancelled(true);
            return;
        }

        switch (blockState.getData()) {
            case Redstone _, Openable _ -> event.setCancelled(true);
            default -> {}
        }
    }

}
