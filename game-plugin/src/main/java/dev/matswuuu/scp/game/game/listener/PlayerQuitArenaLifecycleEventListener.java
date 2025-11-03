package dev.matswuuu.scp.game.game.listener;

import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.game.PlayerGameLifecycle;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerQuitArenaEvent;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitArenaLifecycleEventListener
        implements BukkitEventListener<PlayerQuitArenaEvent<GameSCPArena>> {

    Set<GameLifecycle> gameLifecycles;

    @Override
    public void onEvent(PlayerQuitArenaEvent<GameSCPArena> event) {
        var player = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getPlayer());
        var arena = event.getArena();

        for (var gameLifecycle : gameLifecycles) {
            if (gameLifecycle instanceof PlayerGameLifecycle playerGameLifecycle) {
                playerGameLifecycle.onPlayerQuit(player, arena);
            }
        }
    }

}
