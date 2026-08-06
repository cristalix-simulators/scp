package dev.matswuuu.sprukkit.wada.board.mongo;


import dev.matswuuu.sprukkit.pattern.FormattingService;
import dev.matswuuu.sprukkit.statistic.StatisticService;
import dev.matswuuu.sprukkit.wada.board.BoardContentProvider;
import dev.matswuuu.sprukkit.wada.board.BoardSelfContentProvider;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.Map;

@ConditionalOnProperty("spring.data.mongodb.host")
@ConfigurationProperties("sprukkit.board.mongo")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MongoPlayerBoardConfiguration {

    Map<String, MongoPlayerBoardProperties> boards = Map.of();

    @Bean
    public BoardContentProvider mongoPlayerContentProvider(StatisticService statisticService,
                                                           FormattingService formattingService,
                                                           IPermissionService permissionService) {
        return new MongoPlayerBoardContentProvider(this, formattingService, permissionService, statisticService);
    }


    @Bean
    public BoardSelfContentProvider mongoPlayerSelfContentProvider(StatisticService statisticService,
                                                                   FormattingService formattingService,
                                                                   IPermissionService permissionService) {
        return new MongoPlayerBoardSelfContentProvider(this, statisticService, formattingService, permissionService);
    }

}
