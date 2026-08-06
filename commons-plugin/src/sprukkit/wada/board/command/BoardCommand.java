package dev.matswuuu.sprukkit.wada.board.command;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.IBukkitCommanderService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoardCommand {

    public static final String PERMISSION = "sprukkit.board";

    BoardUpdateCommand boardUpdateCommand;

    @PostConstruct
    public void register() {
        var command = BukkitCommand.builder()
                .name("board")
                .permission(PERMISSION)
                .subCommand(boardUpdateCommand.build())
                .build();
        IBukkitCommanderService.get().registerCommand(command);
    }

}
