package dev.matswuuu.scp.lobby.plugin.arena;

import dev.matswuuu.sprukkit.multiarena.data.arena.ArenaProperties;
import dev.matswuuu.sprukkit.multiarena.data.queue.QueueProperties;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Scheduled;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmInfo;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Configuration
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCPArenaConfiguration {

    IRealmService realmService;

    @NonFinal
    double total;

    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void updateTotalOnline() {
        realmService.fillRealmMap().thenAccept(_ ->
            total = realmService.getRealms().stream()
                    .mapToInt(RealmInfo::getCurrentPlayers)
                    .sum() / 2D
        );
    }

    @Primary
    @Bean
    public Function<ArenaProperties, QueueProperties> queuePropertiesProvider() {
        return arenaProperties -> {
            int initPlayers;
            if (arenaProperties.getType().equals("TEST")) {
                initPlayers = arenaProperties.getInitPlayers();
            } else {
                var min = arenaProperties.getMinPlayers();
                var max = arenaProperties.getMaxPlayers();
                var percent = total / (total + 1_500);
                // easeInOutQuad
                var scale = percent < 0.5 ? 2 * percent * percent : 1 - Math.pow(-2 * percent + 2, 2) / 2;
                initPlayers = (int) (min + (max - min) * scale);
            }

            return new QueueProperties(
                    arenaProperties.getName(),
                    arenaProperties.getType(),
                    arenaProperties.getMinPlayers(),
                    arenaProperties.getMaxPlayers(),
                    initPlayers
            );
        };
    }

}
