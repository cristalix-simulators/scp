package dev.matswuuu.sprukkit.guide.command;

import dev.matswuuu.guide.GuideService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.type.CommandExecutorType;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GuideSkipCommand {

    GuideService guideService;

    public BukkitCommand build() {
        return BukkitCommand.builder()
                .name("skip")
                .allowedExecutors(CommandExecutorType.PLAYER)
                .handler(exec -> guideService.askSkipGuide(exec.getSender().getPlayer().getBungeePlayer()))
                .build();
    }

}
