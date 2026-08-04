package dev.matswuuu.sprukkit.statistic;

import dev.matswuuu.sprukkit.statistic.data.StatisticData;
import dev.matswuuu.sprukkit.statistic.repository.StatisticRepository;
import jakarta.annotation.PreDestroy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.scheduling.annotation.Scheduled;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatisticServiceImpl implements StatisticService {

    private static final long SAVE_PERIOD = 30 * 60 * 1000;

    Map<String, StatisticData> cacheStatistics = Collections.synchronizedMap(new HashMap<>());
    StatisticRepository statisticRepository;
    ReactiveMongoTemplate mongoTemplate;

    @Scheduled(fixedRate = SAVE_PERIOD)
    @Override
    public void saveCacheStatistics() {
        var values = cacheStatistics.values();
        if (values.isEmpty()) {
            return;
        }

        statisticRepository.saveAll(values)
                .count()
                .doOnSuccess(count -> log.info("Saved {} statistics", count))
                .doFinally(_ -> cacheStatistics.clear())
                .subscribe();
    }

    @PreDestroy
    public void preDestroy() {
        saveCacheStatistics();
    }

    private MatchOperation matchOperation(SearchOptions searchOptions) {
        var criteria = new Criteria();

        var key = searchOptions.key();
        var keyValue = searchOptions.keyValue();
        if (key != null && keyValue != null) {
            criteria = criteria.and(key).is(keyValue);
        }

        var from = searchOptions.from();
        var to = searchOptions.to();
        if (from != null) {
            criteria = criteria.and("date").gte(from.toInstant(ZoneOffset.UTC));
            if (to != null) {
                criteria = criteria.lte(to.toInstant(ZoneOffset.UTC));
            }
        }

        var hidden = searchOptions.hiddenPlayers();
        if (hidden != null) {
            criteria = criteria.and("_id").nin(hidden);
        }

        if (hidden != null) {
            criteria = criteria.and("uniqueId").nin(hidden);
        }

        return Aggregation.match(criteria);
    }


    @Override
    public Flux<LeaderboardEntry> getLeaderboard(@NotNull SearchOptions searchOptions, int limit) {

        var aggregation = Aggregation.newAggregation(
                matchOperation(searchOptions),
                Aggregation.group("uniqueId").sum("value").as("total"),
                SetWindowFieldsOperation.builder()
                        .sortBy(Sort.by(Sort.Direction.DESC, "total"))
                        .output(DocumentOperators.rank()).as("rank")
                        .build(),
                Aggregation.limit(limit)
        );

        String collection = mongoTemplate.getCollectionName(StatisticData.class);

        return mongoTemplate.aggregate(aggregation, collection, LeaderboardEntry.class);
    }

    @Override
    public Mono<LeaderboardEntry> getLeaderboardEntry(@NotNull SearchOptions searchOptions,
                                                      @NotNull UUID id) {

        var aggregation = Aggregation.newAggregation(
                matchOperation(searchOptions),
                Aggregation.group("uniqueId").sum("value").as("total"),
                SetWindowFieldsOperation.builder()
                        .sortBy(Sort.by(Sort.Direction.DESC, "total"))
                        .output(DocumentOperators.rank()).as("rank")
                        .build(),
                Aggregation.match(Criteria.where("_id").is(id))
        );

        String collection = mongoTemplate.getCollectionName(StatisticData.class);

        return mongoTemplate.aggregate(aggregation, collection, LeaderboardEntry.class)
                .singleOrEmpty();
    }

    @Override
    public Flux<LeaderboardEntry> getLeaderboard(@NotNull String collectionName,
                                                 @NotNull String path,
                                                 @NotNull SearchOptions searchOptions,
                                                 int limit) {

        var aggregation = Aggregation.newAggregation(
                matchOperation(searchOptions),
                SetWindowFieldsOperation.builder()
                        .sortBy(Sort.by(Sort.Direction.DESC, path))
                        .output(DocumentOperators.rank()).as("rank")
                        .build(),
                Aggregation.project("_id", "rank")
                        .andExpression("$" + path).as("total"),
                Aggregation.limit(limit)
        );

        return mongoTemplate.aggregate(aggregation, collectionName, LeaderboardEntry.class);
    }

    @Override
    public Mono<LeaderboardEntry> getLeaderboardEntry(@NotNull String collectionName,
                                                      @NotNull String path,
                                                      @NotNull UUID id) {

        var aggregation = Aggregation.newAggregation(
                SetWindowFieldsOperation.builder()
                        .sortBy(Sort.by(Sort.Direction.DESC, path))
                        .output(DocumentOperators.rank()).as("rank")
                        .build(),
                Aggregation.project("_id", "rank")
                        .andExpression("$" + path).as("total"),
                Aggregation.match(Criteria.where("_id").is(id))
        );

        return mongoTemplate.aggregate(aggregation, collectionName, LeaderboardEntry.class)
                .singleOrEmpty();
    }

    @Override
    public void addStatistic(@NotNull UUID id,
                             @NotNull String key,
                             double value) {
        var cacheKey = id + key;
        cacheStatistics.compute(cacheKey, (_, existing) -> {
            if (existing == null) {
                var data = new StatisticData();
                data.setUniqueId(id);
                data.setKey(key);
                data.setDate(LocalDateTime.now());
                data.setValue(value);
                return data;
            } else {
                existing.setValue(existing.getValue() + value);
                return existing;
            }
        });
    }

}
