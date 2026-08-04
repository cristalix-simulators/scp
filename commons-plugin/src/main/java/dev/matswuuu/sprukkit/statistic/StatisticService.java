package dev.matswuuu.sprukkit.statistic;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface StatisticService {

    void saveCacheStatistics();

    Flux<LeaderboardEntry> getLeaderboard(@NotNull SearchOptions searchOptions,
                                          @Range(from = 1, to = Integer.MAX_VALUE) int limit);

    Mono<LeaderboardEntry> getLeaderboardEntry(@NotNull SearchOptions searchOptions,
                                               @NotNull UUID id);

    Flux<LeaderboardEntry> getLeaderboard(@NotNull String collectionName,
                                          @NotNull String path,
                                          @NotNull SearchOptions searchOptions,
                                          @Range(from = 1, to = Integer.MAX_VALUE) int limit);

    Mono<LeaderboardEntry> getLeaderboardEntry(@NotNull String collectionName,
                                               @NotNull String path,
                                               @NotNull UUID id);

    void addStatistic(@NotNull UUID id,
                      @NotNull String key,
                      double value);

}
