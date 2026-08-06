package dev.matswuuu.scp.queue.command.completer;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.sprukkit.multiarena.arena.configuration.MultiArenaConfig;
import org.bukkit.util.StringUtil;

import java.util.List;

public class QueueTypeCompleter {

    private final ConfigSupplier<MultiArenaConfig> arenaConfig;

    public QueueTypeCompleter(ConfigSupplier<MultiArenaConfig> arenaConfig) {
        this.arenaConfig = arenaConfig;
    }

    public List<String> complete(String[] args) {
        var tags = arenaConfig.get().getTags();
        var name = args[0];
        if (!tags.containsKey(name)) return List.of();

        var lastWord = args[args.length - 1];
        return tags.get(name).keySet().stream()
                .filter(type -> StringUtil.startsWithIgnoreCase(type, lastWord))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

}
