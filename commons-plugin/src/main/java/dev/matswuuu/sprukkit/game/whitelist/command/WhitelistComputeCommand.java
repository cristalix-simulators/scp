package dev.matswuuu.sprukkit.game.whitelist.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Length;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.game.whitelist.WhitelistManager;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;

@SubCommand(
        parent = WhitelistCommand.class,
        value = @Command(
                aliases = "white",
                permissions = "sprukkit.command.util.whitelist.whitelist",
                description = "sprukkit.command.default.whitelist.white.description"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class WhitelistComputeCommand {

    SchedulerService schedulerService;
    WhitelistManager whiteListManager;

    @CommandHandler
    public void execute(@Sender CommandSender commandSender,
                        @Completer(PlayerCompleterHandler.class) @Length(min = 4, max = 16) String playerName) {
        if (commandSender.getName().equals(playerName)) {
            I18n.sendTranslatableMessage(commandSender, "sprukkit.whitelist.can-not-interact-with-self");
            return;
        }

        IAccountService.get().getUuidByName(playerName).thenAcceptAsync(playerId -> {
            if (playerId == null) {
                I18n.sendTranslatableMessage(
                        commandSender, "sprukkit.whitelist.player-not-found", playerName);
                return;
            }

            if (whiteListManager.isWhitelisted(playerId)) {
                var player = Bukkit.getPlayer(playerId);
                if (player != null)
                    schedulerService.runTask(() -> player.kickPlayer("§cYou were removed from the whitelist!"));

                whiteListManager.removeFromList(playerId);
                I18n.sendTranslatableMessage(commandSender,
                        "sprukkit.command.default.whitelist.white.player-was-removed", playerName);
            } else {
                whiteListManager.addToWhitelist(playerId);
                I18n.sendTranslatableMessage(commandSender,
                        "sprukkit.command.default.whitelist.white.player-was-added", playerName);
            }
        });
    }

}