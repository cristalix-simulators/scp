package dev.matswuuu.scp.game.player.listener.gamemode;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerDeathGameModeEventListener
        implements BukkitEventListener<PlayerDeathEvent> {

    @Override
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public void onEvent(PlayerDeathEvent event) {
        var player = event.getEntity();
        player.setGameMode(GameMode.SPECTATOR);

        var world = player.getWorld();
        for (var stack : event.getDrops()) {
            if (stack != null && stack.getType() != Material.AIR) {
                world.dropItemNaturally(player.getLocation(), stack);
            }
        }
        player.getInventory().clear();

        event.setCancelled(true);
    }

}
