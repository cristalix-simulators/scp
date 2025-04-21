package dev.matswuuu.scp.lobby.plugin.target.initializer;

import dev.matswuuu.scp.lobby.plugin.target.TargetEntityService;
import dev.matswuuu.scp.lobby.plugin.target.configuration.TargetEntityProperties;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TargetEntityInitializer {

    TargetEntityService targetService;
    Collection<TargetEntityProperties> targets;

    @PostConstruct
    public void init() {
        for (var target : targets) {
            targetService.spawnTarget(target);
        }
    }

}
