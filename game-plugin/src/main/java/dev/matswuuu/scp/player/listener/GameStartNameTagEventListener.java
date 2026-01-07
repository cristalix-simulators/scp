package dev.matswuuu.scp.player.listener;

import dev.matswuuu.scp.game.event.GameStartEvent;
import dev.matswuuu.scp.player.GameSessionPlayerService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GameStartNameTagEventListener
        implements BukkitEventListener<GameStartEvent> {

    GameSessionPlayerService playerService;

    @Override
    public void onEvent(GameStartEvent event) {
        var arena = event.getArena();
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            playerService.setNameTags(scpPlayer, Collections.emptyList());
        }
    }

}
