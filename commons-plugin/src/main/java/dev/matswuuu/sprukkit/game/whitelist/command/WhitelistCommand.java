package dev.matswuuu.sprukkit.game.whitelist.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "whitelist",
        permissions = "sprukkit.command.util.whitelist",
        description = "sprukkit.command.default.whitelist.description",
        executable = false
)
@Component
public class WhitelistCommand {

}
