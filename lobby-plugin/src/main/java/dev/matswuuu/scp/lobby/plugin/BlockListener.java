package dev.matswuuu.scp.lobby.plugin;

import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import net.diamondden.event.BlockFallsEvent;
import org.bukkit.event.block.*;
import org.springframework.stereotype.Component;

@Component
public class BlockListener {

    @GenericEventHandler
    public void onBlockPhysics(BlockPhysicsEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void onBlockFalls(BlockFallsEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void onBlockGrow(BlockGrowEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void onBlockBurn(BlockBurnEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void onBlockSpread(BlockSpreadEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void onBlockIgnite(BlockIgniteEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void onBlockFade(BlockFadeEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void onBlockForm(BlockFormEvent event) {
        event.setCancelled(true);
    }

    @GenericEventHandler
    public void onLeavesDecay(LeavesDecayEvent event) {
        event.setCancelled(true);
    }

}
