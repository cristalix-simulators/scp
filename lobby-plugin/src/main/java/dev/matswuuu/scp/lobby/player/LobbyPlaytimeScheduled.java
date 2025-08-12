package dev.matswuuu.scp.lobby.player;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.player.data.TopDataKey;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LobbyPlaytimeScheduled {

    private static final long MILLIS = TimeUnit.MINUTES.toMillis(1);

    LobbySessionPlayerService playerService;
    GamePlayerService gamePlayerService;

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void update() {
        for (var gamePlayer : gamePlayerService.<SCPGamePlayer>getOnlineGamePlayers()) {
            playerService.addStatistics(gamePlayer, TopDataKey.LOBBY_PLAYTIME, MILLIS);
        }
    }

}
