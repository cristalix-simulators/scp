package dev.matswuuu.scp.game.player.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import net.minecraft.server.v1_12_R1.BlockVine;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerMoveEvent;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
public class PlayerMoveClimbEventListener
        implements BukkitEventListener<PlayerMoveEvent> {

    private static final Set<Material> DISABLED = Set.of(Material.VINE, Material.LADDER);

    @Override
    public void onEvent(PlayerMoveEvent event) {
        var player = event.getPlayer();
        var block = player.getLocation().getBlock();
        if (!DISABLED.contains(block.getType())) return;

        var to = event.getTo();
        var from = event.getFrom();
        if (to.getY() > from.getY()) {
            var newTo = from.clone();
            newTo.setYaw(to.getYaw());
            newTo.setPitch(to.getPitch());
            event.setTo(newTo);
        }
    }

}
