package dev.matswuuu.scp.player.listener;

import dev.matswuuu.message.event.ModLoadedEvent;
import dev.matswuuu.scp.player.SCPPlayerInitializer;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ModLoadedEventListener implements Listener {

    private final SCPPlayerInitializer playerInitializer;

    public ModLoadedEventListener(SCPPlayerInitializer playerInitializer) {
        this.playerInitializer = playerInitializer;
    }

    @EventHandler
    public void onEvent(ModLoadedEvent event) {
        Player player = event.getPlayer();
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        playerInitializer.initializeMods(gamePlayer);
    }

}
