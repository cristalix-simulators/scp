package dev.matswuuu.sprukkit.wada.menu.top.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.statistic.LeaderboardEntry;
import dev.matswuuu.sprukkit.statistic.SearchOptions;
import dev.matswuuu.sprukkit.statistic.StatisticService;
import dev.matswuuu.sprukkit.wada.menu.top.TopService;
import gg.cristalix.wada.component.menu.top.data.type.TopType;
import gg.cristalix.wada.component.menu.top.event.GlobalTopRequestEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import reactor.core.publisher.Flux;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GlobalTopRequestEventListener
        implements BukkitEventListener<GlobalTopRequestEvent> {

    StatisticService statisticService;
    TopService topService;

    @Async
    @Override
    public void onEvent(GlobalTopRequestEvent event) {
        var player = event.getPlayer();
        var fields = event.getFields();
        var topProperties = topService.getSettings();

        var field = topProperties.getRequiredField(fields.get(TopType.KEY));
        var statistics = topProperties.getStatistics(field, fields.get(TopType.STATISTIC));
        var timeFilter = topProperties.getTimeFilter(fields.get(TopType.TIME));
        var type = topProperties.getType(field, fields.get(TopType.TYPE));

        var hiddenPlayers = topProperties.getHiddenPlayers();
        var collectionName = topProperties.getCollectionName();
        var limit = topProperties.getLimit();

        Flux<LeaderboardEntry> entries = null;

        var path = statistics.getPath().get(timeFilter.getKey());

        var dataPeriod = timeFilter.getDataPeriod();
        if (dataPeriod != null) {
            if (dataPeriod.isPositive()) {
                var options = new SearchOptions()
                        .key("key")
                        .keyValue(path)
                        .period(dataPeriod)
                        .hiddenPlayers(hiddenPlayers);
                entries = statisticService.getLeaderboard(options, limit);
            } else {
                var options = new SearchOptions()
                        .hiddenPlayers(hiddenPlayers);
                entries = statisticService.getLeaderboard(collectionName, path, options, limit);
            }
        }

        topService.loadTop(statistics, entries, player);
    }

}
