package dev.matswuuu.scp.queue.command;

import dev.matswuuu.scp.util.SprukkitTranslate;
import dev.matswuuu.scp.queue.QueueService;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.BooleanArgument;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;

public class LeaveQueueCommand extends BukkitCommand {

    private final QueueService queueService;
    private final BooleanArgument withPartyArgument = new BooleanArgument("withParty");

    public LeaveQueueCommand(QueueService queueService) {
        super("leave", SprukkitTranslate.COMMAND_QUEUE_LEAVE_DESCRIPTION);
        this.queueService = queueService;
        setAllowedExecutors(CommandExecutorType.PLAYER);

        withPartyArgument.setRequired(false);

        setArguments(withPartyArgument);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var sender = execution.getSender().getPlayer();
        var withParty = Boolean.TRUE.equals(execution.getArgumentValue(withPartyArgument));

        queueService.leaveQueue(sender.getUniqueId(), withParty);
    }

}
