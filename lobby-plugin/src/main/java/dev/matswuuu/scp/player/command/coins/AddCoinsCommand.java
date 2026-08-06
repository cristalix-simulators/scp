package dev.matswuuu.scp.player.command.coins;

import dev.matswuuu.scp.player.LobbyPlayerService;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.IntegerArgument;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class AddCoinsCommand extends BukkitCommand {

    public static final String PERMISSION = CoinsCommand.PERMISSION + ".add";

    private final LobbyPlayerService playerService;
    private final PlayerArgument target = new PlayerArgument("target");
    private final IntegerArgument coins = new IntegerArgument("coins");

    public AddCoinsCommand(LobbyPlayerService playerService) {
        super("add");
        this.playerService = playerService;
        setPermission(PERMISSION);
        setArguments(target, coins);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var targetPlayer = execution.getArgumentValue(target).getPlayer();
        var coinsValue = execution.getArgumentValue(coins);
        SCPGamePlayer gamePlayer = targetPlayer.getBungeePlayer();
        playerService.addCoins(gamePlayer, coinsValue);
    }

}
