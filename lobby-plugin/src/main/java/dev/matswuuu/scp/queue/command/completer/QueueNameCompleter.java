package dev.matswuuu.scp.queue.command.completer;

import dev.matswuuu.sprukkit.multiarena.arena.configuration.MultiArenaConfig;

import java.util.List;

public class QueueNameCompleter {

    private final MultiArenaConfig arenaConfig;

    public QueueNameCompleter(MultiArenaConfig arenaConfig) {
        this.arenaConfig = arenaConfig;
    }

    public List<String> complete() {
        return List.copyOf(arenaConfig.getTags().keySet());
    }

}
