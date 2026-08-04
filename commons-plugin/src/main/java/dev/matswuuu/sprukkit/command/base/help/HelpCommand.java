package dev.matswuuu.sprukkit.command.base.help;

import dev.matswuuu.sprukkit.command.CommandManager;
import dev.matswuuu.sprukkit.command.CommandUtil;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.configuration.PluginInitializedEvent;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.command.ICommandService;

import java.util.ArrayList;

@Command(
        aliases = {"help", "?"},
        description = "sprukkit.command.default.help.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HelpCommand {

    CommandManager commandManager;

    @EventListener(PluginInitializedEvent.class)
    public void unregisterDefault(PluginInitializedEvent event) {
        var commandService = CoreApi.get().getService(ICommandService.class);
        commandService.getCommandDispatcher().getRoot().removeChild("help");
    }

    @Cooldown(value = 2, id = "help")
    @CommandHandler
    public void execute(@Sender CommandSender sender) {
        var args = new ArrayList<>();
        for (var command : commandManager.getCommands()) {
            if (CommandUtil.hasPermissions(sender, command))
                args.addAll(commandManager.getHelpMessage(sender, command));
        }
        I18n.sendTranslatableMessage(sender, "sprukkit.command.help-message", args.toArray());
    }

}
