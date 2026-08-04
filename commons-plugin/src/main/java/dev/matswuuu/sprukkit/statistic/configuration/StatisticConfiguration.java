package dev.matswuuu.sprukkit.statistic.configuration;

import dev.matswuuu.sprukkit.statistic.StatisticService;
import dev.matswuuu.sprukkit.statistic.StatisticServiceImpl;
import dev.matswuuu.sprukkit.statistic.repository.StatisticRepository;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;

@AutoConfiguration
public class StatisticConfiguration {

    @ConditionalOnBean(StatisticRepository.class)
    @Bean
    public StatisticService statisticService(StatisticRepository statisticRepository,
                                             ReactiveMongoTemplate mongoTemplate) {
        return new StatisticServiceImpl(statisticRepository, mongoTemplate);
    }

}
