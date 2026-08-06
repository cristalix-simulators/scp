package dev.matswuuu.sprukkit.wada.board.command;

import dev.matswuuu.sprukkit.wada.board.BoardService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.commander.BukkitCommand;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoardUpdateCommand {

    public static final String PERMISSION = BoardCommand.PERMISSION + ".update";

    BoardService boardService;

    public BukkitCommand build() {
        return BukkitCommand.builder()
                .name("update")
                .permission(PERMISSION)
                .handler(exec -> boardService.updateBoards(true))
                .build();
    }

}
