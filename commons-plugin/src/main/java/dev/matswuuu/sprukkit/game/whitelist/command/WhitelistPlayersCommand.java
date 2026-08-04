package dev.matswuuu.sprukkit.game.whitelist.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.whitelist.WhitelistManager;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@SubCommand(
        parent = WhitelistCommand.class,
        value = @Command(
                aliases = "players",
                permissions = "sprukkit.command.util.blacklist",
                description = "sprukkit.command.default.whitelist.players.description"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class WhitelistPlayersCommand {

    WhitelistManager whiteListManager;

    private String joinNames(List<String> names) {
        return names.stream()
                .map(name -> "§9" + name + (names.indexOf(name) == names.size() - 1 ? "" : "§r, "))
                .collect(Collectors.joining());
    }

    @CommandHandler
    public void execute(@Sender CommandSender commandSender) {
        whiteListManager.getWhitelistedPlayers().thenAcceptAsync(names ->
                I18n.sendTranslatableMessage(commandSender,
                        "sprukkit.whitelist.whitelisted-players", joinNames(names))
        );
        whiteListManager.getBlacklistedPlayers().thenAcceptAsync(names ->
                I18n.sendTranslatableMessage(commandSender,
                        "sprukkit.whitelist.blacklisted-players", joinNames(names))
        );
    }

}