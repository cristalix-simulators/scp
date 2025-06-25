package dev.matswuuu.scp.game.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Range;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(
        aliases = "walk-speed",
        permissions = "scp.walk-speed"
)
@Component
public class WalkSpeedCommand {

    @CommandHandler
    public void execute(@Completer(PlayerCompleterHandler.class) Player target,
                        @Range(min = 0, max = 1) float walkSpeed) {
        target.setWalkSpeed(walkSpeed);
    }

}
