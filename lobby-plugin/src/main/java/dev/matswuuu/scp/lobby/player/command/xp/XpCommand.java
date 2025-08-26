package dev.matswuuu.scp.lobby.player.command.xp;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "xp",
        permissions = XpCommand.PERMISSION,
        executable = false
)
@Component
public class XpCommand {

    public static final String PERMISSION = "scp.xp";

}
