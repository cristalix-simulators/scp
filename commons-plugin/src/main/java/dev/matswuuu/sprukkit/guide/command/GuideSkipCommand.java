package dev.matswuuu.sprukkit.guide.command;

import dev.matswuuu.guide.GuideService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@SubCommand(
        parent = GuideCommand.class,
        value = @Command(
                aliases = "skip"
        )
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GuideSkipCommand {

    GuideService guideService;

    @CommandHandler
    public void execute(@Sender Player player) {
        guideService.askSkipGuide(player.getBungeePlayer());
    }

}
