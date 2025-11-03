package dev.matswuuu.scp.lobby.map.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "map.yml",
        executable = false,
        permissions = MapCommand.PERMISSION
)
@Component
public class MapCommand {

    public static final String PERMISSION = "scp.map.yml";

}
