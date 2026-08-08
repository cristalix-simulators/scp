package dev.matswuuu.scp.season;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.player.StatisticsKey;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.database.document.IDocument;
import ru.cristalix.core.statistic.IPlayerStatisticService;
import ru.cristalix.core.statistic.StatisticPeriod;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class SeasonService {

    private final ConfigSupplier<SeasonConfig> seasonConfig;
    private final IPlayerStatisticService statisticService;

    public SeasonService(ConfigSupplier<SeasonConfig> seasonConfig,
                         IPlayerStatisticService statisticService) {
        this.seasonConfig = seasonConfig;
        this.statisticService = statisticService;
    }

    public StatisticPeriod getPeriod() {
        return seasonConfig.get().getPeriod();
    }

    public String getCurrentSeasonId() {
        return getPeriod().getUniqueId();
    }

    public String getDisplayName() {
        return seasonConfig.get().getDisplayNameFormat().formatted(getCurrentSeasonId());
    }

    public CompletableFuture<IDocument> addSeasonStatistic(UUID playerId, StatisticsKey key, long value) {
        return statisticService.addStatistic(playerId, key.name(), value);
    }

    public CompletableFuture<IDocument> getSeasonStatistic(UUID playerId) {
        return statisticService.requestStatistic(playerId, getPeriod());
    }

}
