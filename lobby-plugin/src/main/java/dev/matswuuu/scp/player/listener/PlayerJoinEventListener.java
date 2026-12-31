package dev.matswuuu.scp.player.listener;

import dev.matswuuu.scp.player.SCPPlayerInitializer;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinEventListener implements Listener {

    private final SCPPlayerInitializer playerInitializer;

    public PlayerJoinEventListener(SCPPlayerInitializer playerInitializer) {
        this.playerInitializer = playerInitializer;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        if (gamePlayer == null) return;
        playerInitializer.initializePlayer(gamePlayer);
    }

}
