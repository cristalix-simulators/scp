package dev.matswuuu.sprukkit.command.base.debug;

import ru.cristalix.core.i18n.I18n;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.IBukkitCommanderService;
import ru.cristalix.core.commander.argument.PlayerArgument;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DebugCommand {

    DebugManager debugManager;

    @PostConstruct
    public void register() {
        var player = PlayerArgument.builder().name("player").required(false).ignoreInvalid(true).build();

        var command = BukkitCommand.builder()
                .name("debug")
                .description("sprukkit.command.default.debug.description")
                .permission("sprukkit.command.util.debug")
                .argument(player)
                .handler(exec -> {
                    var sender = exec.getSender().getDelegate();
                    var info = exec.getArgumentValue(player);
                    var target = info == null ? null : info.getPlayer();

                    var senderName = sender.getName();
                    if (debugManager.isActive(senderName)) {
                        debugManager.remove(senderName);
                        I18n.sendTranslatableMessage(sender, "sprukkit.command.default.debug.disabled");
                    } else {
                        if (target == null && sender instanceof Player p) target = p;
                        else if (target == null) {
                            var players = Bukkit.getOnlinePlayers();
                            if (players.isEmpty()) {
                                sender.sendMessage("You're not a player and no players are online, so cannot attach to somebody.");
                                return;
                            }

                            target = players.iterator().next();
                            sender.sendMessage("You're not a player. Attached to '%s'.".formatted(target.getName()));
                        }

                        debugManager.addActive(sender, target);
                        I18n.sendTranslatableMessage(sender, "sprukkit.command.default.debug.enabled");
                    }
                })
                .build();

        IBukkitCommanderService.get().registerCommand(command);
    }

}
