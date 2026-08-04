package dev.matswuuu.sprukkit.wada.menu.top.configuration;

import dev.matswuuu.sprukkit.statistic.StatisticService;
import dev.matswuuu.sprukkit.wada.menu.top.TopService;
import dev.matswuuu.sprukkit.wada.menu.top.listener.GlobalTopRequestEventListener;
import dev.matswuuu.sprukkit.wada.menu.top.listener.PlayerStatsRequestEventListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties("sprukkit.wada.menu.top")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TopMenuConfiguration {

    TopSettingsProperties settings;

    @ConditionalOnProperty("spring.data.mongodb.host")
    @Bean
    public GlobalTopRequestEventListener globalTopRequestEventListener(StatisticService statisticService,
                                                                       TopService topService) {
        return new GlobalTopRequestEventListener(statisticService, topService);
    }

    @ConditionalOnProperty("spring.data.mongodb.host")
    @Bean
    public PlayerStatsRequestEventListener playerStatsRequestEventListener(StatisticService statisticService,
                                                                       TopService topService) {
        return new PlayerStatsRequestEventListener(statisticService, topService);
    }

}
