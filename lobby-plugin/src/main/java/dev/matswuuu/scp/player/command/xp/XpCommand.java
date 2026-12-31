package dev.matswuuu.scp.player.command.xp;

import dev.matswuuu.scp.player.LobbyPlayerService;
import ru.cristalix.core.commander.BukkitCommand;

public class XpCommand extends BukkitCommand {

    public static final String PERMISSION = "scp.xp";

    public XpCommand(LobbyPlayerService playerService) {
        super("xp");
        setPermission(PERMISSION);
        addSubCommand(new GetXpCommand());
        addSubCommand(new AddXpCommand(playerService));
    }

}
