package dev.matswuuu.scp.season;

import dev.matswuuu.scp.player.StatisticsKey;
import lombok.extern.slf4j.Slf4j;
import ru.cristalix.core.data.IPlayerDataService;
import ru.cristalix.core.data.event.PlayerDataLoadEvent;
import ru.cristalix.core.statistic.IPlayerStatisticService;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Slf4j
public class PendingStatistics {

    private final ConcurrentMap<UUID, Map<StatisticsKey, Long>> pending = new ConcurrentHashMap<>();
    private final IPlayerStatisticService statisticService;

    public PendingStatistics(IPlayerDataService playerDataService,
                             IPlayerStatisticService statisticService) {
        this.statisticService = statisticService;
        playerDataService.subscribeToLoad(this::onPlayerDataLoad);
    }

    public void add(UUID playerId, StatisticsKey key, long value) {
        if (value == 0) return;
        pending.computeIfAbsent(playerId, _ -> new ConcurrentHashMap<>()).merge(key, value, Long::sum);
    }

    private void onPlayerDataLoad(PlayerDataLoadEvent event) {
        flush(event.getPlayer().getUniqueId());
    }

    public void flush(UUID playerId) {
        var increments = pending.remove(playerId);
        if (increments == null || increments.isEmpty()) return;

        for (var entry : increments.entrySet()) {
            statisticService.addStatistic(playerId, entry.getKey().name(), entry.getValue())
                    .exceptionally(error -> {
                        log.error("Failed to add statistic '{}' for player '{}'", entry.getKey(), playerId, error);
                        return null;
                    });
        }
    }

}
