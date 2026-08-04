package dev.matswuuu.sprukkit.wada.board.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "board",
        permissions = BoardCommand.PERMISSION,
        executable = false
)
@Component
public class BoardCommand {

    public static final String PERMISSION = "sprukkit.board";

}
