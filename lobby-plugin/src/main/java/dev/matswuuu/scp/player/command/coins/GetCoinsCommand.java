package dev.matswuuu.scp.player.command.coins;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class GetCoinsCommand extends BukkitCommand {

    public static final String PERMISSION = CoinsCommand.PERMISSION + ".get";

    private final PlayerArgument target = new PlayerArgument("target");

    public GetCoinsCommand() {
        super("get");
        setPermission(PERMISSION);
        setArguments(target);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var targetPlayer = execution.<PlayerArgumentInfo>getArgumentValue(target).getPlayer();
        SCPGamePlayer gamePlayer = targetPlayer.getBungeePlayer();
        execution.getSender().sendMessage(String.valueOf(gamePlayer.getCoins()));
    }

}
