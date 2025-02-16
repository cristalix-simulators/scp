package dev.matswuuu.scp.lobby.plugin.command.role;

import dev.matswuuu.scp.lobby.plugin.entity.player.SCPGamePlayer;
import dev.matswuuu.scp.lobby.plugin.service.role.LobbyRoleService;
import dev.matswuuu.scp.plugin.service.role.RoleService;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.library.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@SubCommand(
        parent = RoleCommand.class,
        value = @Command(
                aliases = "set",
                permissions = SetRoleCommand.PERMISSION
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SetRoleCommand {

    public static final String PERMISSION = "scp.role.set";

    LobbyRoleService roleService;

    @CommandHandler
    public void execute(@Sender CommandSender sender,
                        @Completer(RoleCompleter.class) String role,
                        @DefaultValue @Completer(PlayerCompleterHandler.class) Player target) {
        if (target == null && sender instanceof Player player) {
            target = player;
        } else if (!(sender instanceof Player)) {
            sender.sendMessage("Target not found");
            return;
        }

        if (roleService.getRole(role) == null) {
            sender.sendMessage("Role not found");
        } else {
            var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(target);
            roleService.setChosenRole(gamePlayer, role);
        }
    }

}
