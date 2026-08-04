package dev.matswuuu.sprukkit.command;

import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommandManager {

    Set<RegisteredCommand> commands = new HashSet<>();
    Map<String, RegisteredCommand> commandsAliases = new HashMap<>();

    public void registerCommand(RegisteredCommand command) {
        var commandName = command.getName();
        log.debug("Registered command with name {}", commandName);
        commands.add(command);

        commandsAliases.put(commandName, command);
        for (var alias : command.getAliases())
            commandsAliases.put(alias, command);
    }

    public Set<String> getAllowedCommands(CommandSender sender) {
        var allowedCommands = new HashSet<String>();

        commands.stream()
                .filter(c -> CommandUtil.hasPermissions(sender, c))
                .flatMap(c -> Stream.concat(Stream.of(c.getName()), c.getAliases().stream()))
                .collect(Collectors.toCollection(() -> allowedCommands));
        Bukkit.getCommandMap().getKnownCommands().values().stream()
                .filter(c -> sender.hasPermission(c.getPermission()) && CommandUtil.hasPermissions(sender, getRegisteredCommand(c.getName())))
                .map(Command::getName)
                .collect(Collectors.toCollection(() -> allowedCommands));

        return allowedCommands;
    }

    public RegisteredCommand getRegisteredCommand(String name) {
        return commandsAliases.get(name);
    }

    public List<String> getHelpMessage(CommandSender sender, RegisteredCommand command) {
        var args = new ArrayList<String>();

        var subCommands = command.getSubCommands();
        if (subCommands.isEmpty()) {
            var description = command.getDescription();
            var i18n = I18n.of("sprukkit.command.help-message-description",
                    command.getUsageMessage(command),
                    description.isEmpty() ? "sprukkit.command.no-description" : description
            );
            args.add(i18n);
        } else {
            for (var subCommand : command.getSubCommands().values()) {
                if (!CommandUtil.hasPermissions(sender, subCommand)) continue;

                var description = subCommand.getDescription();
                var i18n = I18n.of("sprukkit.command.help-message-description",
                        subCommand.getUsageMessage(command),
                        description.isEmpty() ? "sprukkit.command.no-description" : description
                );
                args.add(i18n);
            }
        }

        return args;
    }

}
