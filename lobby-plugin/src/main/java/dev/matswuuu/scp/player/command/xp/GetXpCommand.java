package dev.matswuuu.scp.player.command.xp;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class GetXpCommand extends BukkitCommand {

    public static final String PERMISSION = XpCommand.PERMISSION + ".get";

    private final PlayerArgument target = new PlayerArgument("target");

    public GetXpCommand() {
        super("get");
        setPermission(PERMISSION);
        setArguments(target);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var targetPlayer = execution.<PlayerArgumentInfo>getArgumentValue(target).getPlayer();
        SCPGamePlayer gamePlayer = targetPlayer.getBungeePlayer();
        execution.getSender().sendMessage(String.valueOf(gamePlayer.getXp()));
    }

}
