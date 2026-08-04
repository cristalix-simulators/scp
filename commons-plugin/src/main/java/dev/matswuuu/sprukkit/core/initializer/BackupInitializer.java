package dev.matswuuu.sprukkit.core.initializer;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.Backups;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BackupInitializer {

    AbstractSpringPlugin plugin;

    @PostConstruct
    public void init() {
        var server = plugin.getServer();
        Backups.install(() ->
                server.dispatchCommand(server.getConsoleSender(), "save-all flush")
        ).ifPresent(t ->
                log.error("Failed to install posix signal (USR1) for backups!", t)
        );
    }

}
