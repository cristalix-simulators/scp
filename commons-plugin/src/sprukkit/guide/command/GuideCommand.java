package dev.matswuuu.sprukkit.guide.command;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.IBukkitCommanderService;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GuideCommand {

    GuideStartCommand guideStartCommand;
    GuideSkipCommand guideSkipCommand;

    @PostConstruct
    public void register() {
        var command = BukkitCommand.builder()
                .name("guide")
                .subCommand(guideStartCommand.build())
                .subCommand(guideSkipCommand.build())
                .build();
        IBukkitCommanderService.get().registerCommand(command);
    }

}
