package dev.matswuuu.sprukkit.command.executor;

import com.google.common.collect.Lists;
import dev.matswuuu.sprukkit.command.CommandManager;
import dev.matswuuu.sprukkit.command.CommandUtil;
import dev.matswuuu.sprukkit.command.exception.sender.SenderCommandException;
import dev.matswuuu.sprukkit.command.executor.args.CommandArgsConverterRegistrar;
import dev.matswuuu.sprukkit.command.executor.args.validation.CommandArgValidatorRegistrar;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CommandExecutor implements org.bukkit.command.CommandExecutor {

    CommandManager commandManager;
    CommandArgsConverterRegistrar commandArgsConverterRegistrar;
    CommandArgValidatorRegistrar commandArgValidatorRegistrar;

    @Override
    public boolean onCommand(CommandSender sender, Command command, String alias, String[] argsArray) {
        var args = Lists.newArrayList(argsArray);
        var parentCommand = commandManager.getRegisteredCommand(alias);
        var registeredCommand = parentCommand.getSubCommand(args);

        if (!CommandUtil.hasPermissions(sender, registeredCommand)) {
            I18n.sendTranslatableMessage(sender, registeredCommand.getPermissionMessage());
            return true;
        }

        if (!registeredCommand.isExecutable()) {
            var helpMessage = commandManager.getHelpMessage(sender, registeredCommand);
            I18n.sendTranslatableMessage(sender, "sprukkit.command.help-message", helpMessage);
            return true;
        }

        try {
            commandArgValidatorRegistrar.validateArgsAmount(
                    registeredCommand.getParameters(), args.size());
            var argsObjects = commandArgsConverterRegistrar.getArgsObjects(
                    sender, registeredCommand, args);

            registeredCommand.execute(argsObjects);
        } catch (SenderCommandException e) {
            I18n.sendTranslatableMessage(sender, e.getSenderErrorMessage());
        } catch (Exception e) {
            I18n.sendTranslatableMessage(sender, "sprukkit.command.error", e.getMessage());
            log.error("Error occurred while executing command {}", alias, e);
        }

        return true;
    }

}
