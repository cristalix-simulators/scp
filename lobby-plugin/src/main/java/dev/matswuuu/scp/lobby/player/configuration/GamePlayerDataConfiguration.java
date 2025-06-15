package dev.matswuuu.scp.lobby.player.configuration;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

@Configuration
public class GamePlayerDataConfiguration {

    @Primary
    @Bean
    public Function<UUID, GamePlayer> gamePlayerCreateFunction() {
        return SCPGamePlayer::new;
    }

}
