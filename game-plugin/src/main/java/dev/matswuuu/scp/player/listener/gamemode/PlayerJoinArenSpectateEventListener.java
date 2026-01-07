package dev.matswuuu.scp.player.listener.gamemode;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinArenSpectateEventListener
        implements BukkitEventListener<PlayerJoinArenaEvent> {

    GameService gameService;

    @Override
    public void onEvent(PlayerJoinArenaEvent event) {
        if (!(event.getArena() instanceof GameSCPArena scpArena)) return;

        var player = event.getPlayer();
        var playerProfile = player.getPlayerProfile();
        if (!playerProfile.hasProperty("spectate")) return;

        player.setGameMode(GameMode.SPECTATOR);
        gameService.updatePlayers(scpArena, Set.of(player));
    }

}
