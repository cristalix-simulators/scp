package dev.matswuuu.scp.queue.command;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.util.SprukkitTranslate;
import dev.matswuuu.sprukkit.multiarena.arena.configuration.MultiArenaConfig;
import dev.matswuuu.scp.queue.QueueService;
import dev.matswuuu.scp.queue.command.completer.QueueNameCompleter;
import dev.matswuuu.scp.queue.command.completer.QueueTypeCompleter;
import gg.cristalix.wada.common.item.ItemBuilder;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.StringArgument;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.function.TabCompleter;
import ru.cristalix.core.commander.type.CommandExecutorType;
import ru.cristalix.core.i18n.I18n;

import java.util.List;

public class JoinQueueCommand extends BukkitCommand {

    private final ConfigSupplier<MultiArenaConfig> arenaConfig;
    private final QueueService queueService;
    private final StringArgument nameArgument = new StringArgument("name");
    private final StringArgument typeArgument = new StringArgument("type");
    private final StringArgument withPartyArgument = new StringArgument("withParty");

    public JoinQueueCommand(ConfigSupplier<MultiArenaConfig> arenaConfig,
                            QueueService queueService,
                            QueueNameCompleter nameCompleter,
                            QueueTypeCompleter typeCompleter) {
        super("join", SprukkitTranslate.COMMAND_QUEUE_JOIN_DESCRIPTION);
        this.arenaConfig = arenaConfig;
        this.queueService = queueService;
        setAllowedExecutors(CommandExecutorType.PLAYER);

        nameArgument.setRequired(false);
        typeArgument.setRequired(false);
        withPartyArgument.setRequired(false);

        nameArgument.setTabCompleter((_, _) -> nameCompleter.complete());
        typeArgument.setTabCompleter(TabCompleter.withExecution(
                (_, _, execution) -> typeCompleter.complete(execution.getArguments())));

        setArguments(nameArgument, typeArgument, withPartyArgument);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var sender = execution.getSender().getPlayer();
        var tags = arenaConfig.get().getTags();

        var name = execution.getArgumentValue(nameArgument);
        var type = execution.getArgumentValue(typeArgument);
        var withParty = execution.getArgumentValue(withPartyArgument);

        if (name == null && tags.size() > 1) {
            var possibleNames = String.join(", ", tags.keySet());
            sender.sendMessage(I18n.of(
                    SprukkitTranslate.COMMAND_QUEUE_JOIN_NAME_REQUIRED, possibleNames));
            return;
        } else if (name == null) {
            name = List.copyOf(tags.keySet()).getFirst();
        }

        if (!tags.containsKey(name)) {
            var possibleNames = String.join(", ", tags.keySet());
            sender.sendMessage(I18n.of(
                    SprukkitTranslate.COMMAND_QUEUE_JOIN_NAME_INVALID, name, possibleNames));
            return;
        }

        var types = List.copyOf(tags.get(name).keySet());
        if (type == null && types.size() > 1) {
            var possibleTypes = String.join(", ", types);
            sender.sendMessage(I18n.of(
                    SprukkitTranslate.COMMAND_QUEUE_JOIN_TYPE_REQUIRED, possibleTypes));
        } else if (type == null) {
            type = types.getFirst();
        }

        if (!types.contains(type)) {
            var possibleTypes = String.join(", ", types);
            sender.sendMessage(I18n.of(
                    SprukkitTranslate.COMMAND_QUEUE_JOIN_TYPE_INVALID, type, possibleTypes));
            return;
        }

        var party = Boolean.parseBoolean(withParty);

        queueService.joinQueue(sender.getUniqueId(), name, type, party);
    }

}
