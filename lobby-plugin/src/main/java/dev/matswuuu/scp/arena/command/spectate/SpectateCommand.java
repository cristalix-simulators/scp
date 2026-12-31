package dev.matswuuu.scp.arena.command.spectate;

import dev.matswuuu.scp.match.MatchService;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.UuidArgument;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;
import ru.cristalix.core.transfer.ITransferService;

public class SpectateCommand extends BukkitCommand {

    private final MatchService matchService;
    private final ITransferService transferService;
    private final UuidArgument arenaId = new UuidArgument("arenaId");

    public SpectateCommand(MatchService matchService, ITransferService transferService) {
        super("spectate");
        this.matchService = matchService;
        this.transferService = transferService;
        setAllowedExecutors(CommandExecutorType.PLAYER);
        setArguments(arenaId);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var player = execution.getSender().getPlayer();
        var arenaIdValue = execution.getArgumentValue(arenaId);

//        var match = matchService.getMatch(arenaIdValue);
//        if (match == null) {
//            player.sendMessage("No match found");
//            return;
//        }
//
//        var playerId = player.getUniqueId();
//        var realm = RealmId.of(match.getRealm());
//        var metadata = Map.of(
//                "arenaId", arenaIdValue.toString(),
//                "spectate", "true"
//        );
//        transferService.transfer(playerId, realm, metadata);
    }

}
