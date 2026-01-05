package dev.matswuuu.scp.game.player.listener.gamemode;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.game.GameService;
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
        implements BukkitEventListener<PlayerJoinArenaEvent<GameSCPArena>> {

    GameService gameService;

    @Override
    public void onEvent(PlayerJoinArenaEvent<GameSCPArena> event) {
        var player = event.getPlayer();
        var playerProfile = player.getPlayerProfile();
        if (!playerProfile.hasProperty("spectate")) return;

        var arena = event.getArena();
        player.setGameMode(GameMode.SPECTATOR);
        gameService.updatePlayers(arena, Set.of(player));
    }

}
