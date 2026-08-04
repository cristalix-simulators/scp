package dev.matswuuu.sprukkit.database.mongo.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.diamondden.api.AsyncPlayerJoinEvent;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AsyncPlayerJoinDataLoadEventListener implements BukkitEventListener<AsyncPlayerJoinEvent> {

    GamePlayerService gamePlayerService;

    @Override
    public void onEvent(AsyncPlayerJoinEvent event) {
        var stopWatch = new StopWatch();
        stopWatch.start("Data load");
        var player = event.getPlayer();
        var playerId = player.getUniqueId();

        gamePlayerService.loadGamePlayer(playerId)
                .doOnError(e -> {
                    log.error("Failed to load data for {}", playerId, e);
                    event.disconnect("Failed to load data. Please try again later. Cause: %s".formatted(e.getMessage()));
                })
                .subscribe(gamePlayer -> {
                    if (PlayerUtil.getConnection(player).isDisconnected()) return;
                    player.setBungeePlayer(gamePlayer);
                    event.allow();

                    stopWatch.stop();
                    log.info("Loaded data for {} in {} ms", playerId, stopWatch.getTotalTimeMillis());
                });
    }

}
