package dev.matswuuu.scp.lobby.player;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import jakarta.annotation.PreDestroy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.openstat.IOpenStatService;
import ru.cristalix.core.openstat.game.GameContext;
import ru.cristalix.core.openstat.game.container.GamePlayerStatisticsContainer;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerStatisticService {

    Cache<UUID, Map<String, Double>> statisticsCache = Caffeine.newBuilder()
            .expireAfterAccess(1, TimeUnit.HOURS)
            .build();
//    IOpenStatService openStatService;
    String game = System.getenv("GAME");
    String season = System.getenv("SEASON_KEY");

    @Async
//    @Scheduled(fixedRate = 10, timeUnit = TimeUnit.MINUTES)
    public void writeStatistics() {
        var containers = new ArrayList<GamePlayerStatisticsContainer>();
        for (var e : statisticsCache.asMap().entrySet()) {
            var playerId = e.getKey();
            var statistics = e.getValue();
            var container = new GamePlayerStatisticsContainer(
                    playerId,
                    new GameContext(game, "default", season),
                    statistics
            );
            containers.add(container);
        }

        if (!containers.isEmpty()) {
//            openStatService.writeGamePlayerStatistics(containers);
            statisticsCache.invalidateAll();
            log.info("Wrote {} statistics", containers.size());
        }
    }

    @PreDestroy
    public void destroy() {
        writeStatistics();
    }

    public void addStatistics(UUID playerId, StatisticsKey key, double value) {
        var map = statisticsCache.get(playerId, _ -> new HashMap<>());
        map.merge(key.name().toLowerCase(), value, Double::sum);
    }

}
