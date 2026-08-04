package dev.matswuuu.sprukkit.core.initializer;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.internal.WEInjector;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WorldEditInitializer {

    AbstractSpringPlugin plugin;

    @PostConstruct
    public void init() {
        WEInjector.inject(plugin.getLogger())
                .ifPresent((t) -> log.error("Injection into WorldEdit has failed"));
    }

}
