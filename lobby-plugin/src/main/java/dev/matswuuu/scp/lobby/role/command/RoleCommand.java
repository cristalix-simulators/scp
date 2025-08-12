package dev.matswuuu.scp.lobby.role.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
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
