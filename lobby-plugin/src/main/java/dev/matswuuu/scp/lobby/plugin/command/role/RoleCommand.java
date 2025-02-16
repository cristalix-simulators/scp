package dev.matswuuu.scp.lobby.plugin.command.role;

import dev.matswuuu.sprukkit.library.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "role",
        executable = false,
        permissions = RoleCommand.PERMISSION
)
@Component
public class RoleCommand {

    public static final String PERMISSION = "scp.role";

}
