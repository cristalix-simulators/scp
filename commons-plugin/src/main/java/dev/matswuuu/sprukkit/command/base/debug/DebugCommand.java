package dev.matswuuu.sprukkit.command.base.debug;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Command(
        aliases = "debug",
        description = "sprukkit.command.default.debug.description",
        permissions = "sprukkit.command.util.debug"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DebugCommand {

    DebugManager debugManager;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(PlayerCompleterHandler.class) @DefaultValue Player player) { 
        var senderName = sender.getName();
        if (debugManager.isActive(senderName)) {
            debugManager.remove(senderName);
            I18n.sendTranslatableMessage(sender, "sprukkit.command.default.debug.disabled");
        } else {
            if (player == null && sender instanceof Player p) player = p;
            else if (player == null) {
                var players = Bukkit.getOnlinePlayers();
                if (players.isEmpty()) {
                    sender.sendMessage("You're not a player and no players are online, so cannot attach to somebody.");
                    return;
                }

                player = players.iterator().next();
                sender.sendMessage("You're not a player. Attached to '%s'.".formatted(player.getName()));
            }

            debugManager.addActive(sender, player);
            I18n.sendTranslatableMessage(sender, "sprukkit.command.default.debug.enabled");
        }


    }

}
