package dev.matswuuu.scp.player.command.xp;

import dev.matswuuu.scp.player.LobbyPlayerService;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.IntegerArgument;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class AddXpCommand extends BukkitCommand {

    public static final String PERMISSION = XpCommand.PERMISSION + ".add";

    private final LobbyPlayerService playerService;
    private final PlayerArgument target = new PlayerArgument("target");
    private final IntegerArgument xp = new IntegerArgument("xp");

    public AddXpCommand(LobbyPlayerService playerService) {
        super("add");
        this.playerService = playerService;
        setPermission(PERMISSION);
        setArguments(target, xp);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var targetPlayer = execution.<PlayerArgumentInfo>getArgumentValue(target).getPlayer();
        var xpValue = execution.getArgumentValue(xp);
        SCPGamePlayer gamePlayer = targetPlayer.getBungeePlayer();
        playerService.addXp(gamePlayer, xpValue);
    }

}
