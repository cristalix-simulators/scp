package dev.matswuuu.sprukkit.wada.menu.top.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.statistic.LeaderboardEntry;
import dev.matswuuu.sprukkit.statistic.SearchOptions;
import dev.matswuuu.sprukkit.statistic.StatisticService;
import dev.matswuuu.sprukkit.wada.menu.top.TopService;
import gg.cristalix.wada.component.menu.top.data.type.TopType;
import gg.cristalix.wada.component.menu.top.event.PlayerStatsRequestEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Async;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerStatsRequestEventListener
        implements BukkitEventListener<PlayerStatsRequestEvent> {

    StatisticService statisticService;
    TopService topService;

    @Async
    @Override
    public void onEvent(PlayerStatsRequestEvent event) {
        var player = event.getPlayer();
        var playerId = event.getWhoRequestId();
        var fields = event.getFields();
        var topProperties = topService.getSettings();

        var field = topProperties.getRequiredField(fields.get(TopType.KEY));
        var timeFilter = topProperties.getTimeFilter(fields.get(TopType.TIME));
        var type = topProperties.getType(field, fields.get(TopType.TYPE));

        var timeFilterKey = timeFilter.getKey();
        var statistics = field.getStatOptions();
        var paths = statistics.stream()
                .map(v -> v.getPath().get(timeFilterKey))
                .toList();

        List<Mono<LeaderboardEntry>> entries = new ArrayList<>();

        var dataPeriod = timeFilter.getDataPeriod();
        if (dataPeriod != null) {
            // TODO: Refactor
            if (dataPeriod.isPositive()) {
                entries = paths.stream()
                        .map(path ->
                                new SearchOptions()
                                        .key("key")
                                        .keyValue(path)
                                        .period(dataPeriod)
                        )
                        .map(options -> statisticService.getLeaderboardEntry(options, playerId))
                        .toList();
            } else {
                var collectionName = topProperties.getCollectionName();
                entries = paths.stream()
                        .map(path -> statisticService.getLeaderboardEntry(collectionName, path, playerId))
                        .toList();
            }
        }

        topService.loadPlayerData(field, player, playerId, Flux.merge(entries));
    }

}
