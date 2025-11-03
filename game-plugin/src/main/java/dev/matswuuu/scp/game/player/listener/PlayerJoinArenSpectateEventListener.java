package dev.matswuuu.scp.game.player.listener;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import org.bukkit.GameMode;
import org.springframework.stereotype.Component;

@Component
public class PlayerJoinArenSpectateEventListener
        implements BukkitEventListener<PlayerJoinArenaEvent<GameSCPArena>> {

    @Override
    public void onEvent(PlayerJoinArenaEvent<GameSCPArena> event) {
        var player = event.getPlayer();
        var playerProfile = player.getPlayerProfile();
        if (playerProfile.hasProperty("spectate")) {
            player.setGameMode(GameMode.SPECTATOR);
        }
    }

}
