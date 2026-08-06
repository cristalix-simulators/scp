package dev.matswuuu.sprukkit.guide.command;

import dev.matswuuu.guide.GuideService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.type.CommandExecutorType;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GuideStartCommand {

    GuideService guideService;

    public BukkitCommand build() {
        return BukkitCommand.builder()
                .name("start")
                .allowedExecutors(CommandExecutorType.PLAYER)
                .handler(exec -> guideService.askStartAgain(exec.getSender().getPlayer().getBungeePlayer()))
                .build();
    }

}
