package dev.matswuuu.sprukkit.statistic.repository;

import dev.matswuuu.sprukkit.statistic.data.StatisticData;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface StatisticRepository extends ReactiveMongoRepository<StatisticData, UUID> {

}
