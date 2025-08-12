package dev.matswuuu.scp.lobby.role.command;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.role.LobbyRoleService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = RoleCommand.class,
        value = @Command(
                aliases = "get"
//                ,
//                permissions = GetRoleCommand.PERMISSION
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GetRoleCommand {

    public static final String PERMISSION = "scp.role.get";

    LobbyRoleService roleService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @DefaultValue @Completer(PlayerCompleterHandler.class) Player target) {
        if (target == null && sender instanceof Player player) {
            target = player;
        } else if (!(sender instanceof Player)) {
            sender.sendMessage("Target not found");
            return;
        }

        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(target);
        var roles = roleService.getSortedRoles(gamePlayer).keySet();
        sender.sendMessage("%s's roles is: %s".formatted(target.getName(), roles));
    }

}
