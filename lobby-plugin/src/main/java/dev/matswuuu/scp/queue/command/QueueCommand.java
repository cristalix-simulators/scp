package dev.matswuuu.scp.queue.command;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.sprukkit.multiarena.arena.configuration.MultiArenaConfig;
import dev.matswuuu.scp.queue.QueueService;
import dev.matswuuu.scp.queue.command.completer.QueueNameCompleter;
import dev.matswuuu.scp.queue.command.completer.QueueTypeCompleter;
import ru.cristalix.core.commander.BukkitCommand;

public class QueueCommand extends BukkitCommand {

    public QueueCommand(QueueService queueService,
                        ConfigSupplier<MultiArenaConfig> arenaConfig) {
        super("queue");

        QueueNameCompleter nameCompleter = new QueueNameCompleter(arenaConfig.get());
        QueueTypeCompleter typeCompleter = new QueueTypeCompleter(arenaConfig.get());
        addSubCommand(new JoinQueueCommand(arenaConfig.get(), queueService, nameCompleter, typeCompleter));
        addSubCommand(new LeaveQueueCommand(queueService));
        addSubCommand(new GetQueueListCommand(queueService, nameCompleter, typeCompleter));
    }

}
