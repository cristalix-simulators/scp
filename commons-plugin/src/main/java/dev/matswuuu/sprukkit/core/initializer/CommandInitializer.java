package dev.matswuuu.sprukkit.core.initializer;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.internal.BukkitInternals;

import java.util.ArrayList;
import java.util.Arrays;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CommandInitializer {

    BukkitInternals bukkitInternals;

    @PostConstruct
    public void init() {
        bukkitInternals.postToMainThreadNextTick(() -> {
            var toRemove = Arrays.asList("plugins", "pl", "version", "ver", "v", "about", "rl", "reload");
            var clone = new ArrayList<String>(toRemove.size() * 3);
            clone.addAll(toRemove);
            clone.addAll(toRemove.stream().map("bukkit:"::concat).toList());
            clone.addAll(toRemove.stream().map("minecraft:"::concat).toList());

            var commands = bukkitInternals.getKnownCommands().keySet();
            clone.forEach(commands::remove);
        });

    }

}
