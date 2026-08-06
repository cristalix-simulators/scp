package dev.matswuuu.scp.player.command.coins;

import dev.matswuuu.scp.player.LobbyPlayerService;
import ru.cristalix.core.commander.BukkitCommand;

public class CoinsCommand extends BukkitCommand {

    public static final String PERMISSION = "scp.coins";

    public CoinsCommand(LobbyPlayerService playerService) {
        super("coins");
        setPermission(PERMISSION);
        addSubCommand(new GetCoinsCommand());
        addSubCommand(new AddCoinsCommand(playerService));
    }

}
