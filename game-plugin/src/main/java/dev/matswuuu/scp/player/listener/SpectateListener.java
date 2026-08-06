package dev.matswuuu.scp.player.listener;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import org.bukkit.GameMode;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import ru.cristalix.core.multiarena.event.PlayerJoinArenaEvent;
import ru.cristalix.core.spectate.event.PlayerStopSpectateEvent;

import java.util.Set;

public class SpectateListener implements Listener {

    private final GameService gameService;

    public SpectateListener(GameService gameService) {
        this.gameService = gameService;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinArenaEvent event) {
        if (!(event.getArena() instanceof GameSCPArena scpArena)) return;

        var player = event.getPlayer();
        if (!player.getPlayerProfile().hasProperty("spectate")) return;

        player.setGameMode(GameMode.SPECTATOR);
        gameService.updatePlayers(scpArena, Set.of(player));
    }

    @EventHandler
    public void onStopSpectate(PlayerStopSpectateEvent event) {
        event.getPlayer().kickPlayer("No reason to stay here");
    }

}
