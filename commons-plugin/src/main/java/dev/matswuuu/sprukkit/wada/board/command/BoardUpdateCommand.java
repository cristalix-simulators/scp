package dev.matswuuu.sprukkit.wada.board.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.wada.board.BoardService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = BoardCommand.class,
        value = @Command(
                aliases = "update",
                permissions = BoardUpdateCommand.PERMISSION
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoardUpdateCommand {

    public static final String PERMISSION = BoardCommand.PERMISSION + ".update";

    BoardService boardService;

    @CommandHandler
    public void execute(@Sender CommandSender sender) {
        boardService.updateBoards(true);
    }

}
