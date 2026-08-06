package dev.matswuuu.scp.queue.command.completer;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.sprukkit.multiarena.arena.configuration.MultiArenaConfig;

import java.util.List;

public class QueueNameCompleter {

    private final ConfigSupplier<MultiArenaConfig> arenaConfig;

    public QueueNameCompleter(ConfigSupplier<MultiArenaConfig> arenaConfig) {
        this.arenaConfig = arenaConfig;
    }

    public List<String> complete() {
        return List.copyOf(arenaConfig.get().getTags().keySet());
    }

}
