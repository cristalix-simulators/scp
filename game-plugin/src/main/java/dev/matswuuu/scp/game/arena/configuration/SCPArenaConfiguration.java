package dev.matswuuu.scp.game.arena.configuration;

import dev.matswuuu.scp.game.SCPArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.event.arena.ArenaCreatedEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.cristalix.core.multiarena.ArenaCreator;

@Configuration
public class SCPArenaConfiguration {

    @Bean
    public ArenaCreator<SprukkitArena> arenaCreator() {
        return SCPArena::new;
    }

}
