package dev.matswuuu.scp.queue.command;

import dev.matswuuu.scp.util.SprukkitTranslate;
import dev.matswuuu.scp.queue.QueueService;
import dev.matswuuu.scp.queue.command.completer.QueueNameCompleter;
import dev.matswuuu.scp.queue.command.completer.QueueTypeCompleter;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.StringArgument;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.function.TabCompleter;

public class GetQueueListCommand extends BukkitCommand {

    public static final String PERMISSION = "sprukkit.multi-arena.command.queue.list";

    private final QueueService queueService;
    private final StringArgument nameArgument = new StringArgument("name");
    private final StringArgument typeArgument = new StringArgument("type");

    public GetQueueListCommand(QueueService queueService,
                               QueueNameCompleter nameCompleter,
                               QueueTypeCompleter typeCompleter) {
        super("list", SprukkitTranslate.COMMAND_QUEUE_JOIN_DESCRIPTION);
        setPermission(PERMISSION);
        this.queueService = queueService;

        nameArgument.setRequired(false);
        typeArgument.setRequired(false);

        nameArgument.setTabCompleter((sender, lastWord) -> nameCompleter.complete());
        typeArgument.setTabCompleter(TabCompleter.withExecution(
                (sender, lastWord, execution) -> typeCompleter.complete(execution.getArguments())));

        setArguments(nameArgument, typeArgument);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var name = execution.getArgumentValue(nameArgument);
        var type = execution.getArgumentValue(typeArgument);
        System.out.println(queueService.getQueueList(name, type));
    }

}
