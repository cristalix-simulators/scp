package dev.matswuuu.scp.lobby.player.command.coins;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "coins",
        permissions = CoinsCommand.PERMISSION,
        executable = false
)
@Component
public class CoinsCommand {

    public static final String PERMISSION = "scp.coins";

}
