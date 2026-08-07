package dev.matswuuu.scp.role.command;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.role.LobbyRoleService;
import org.bukkit.entity.Player;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class GetRoleCommand extends BukkitCommand {

    public static final String PERMISSION = RoleCommand.PERMISSION + ".get";

    private final LobbyRoleService roleService;
    private final PlayerArgument target = new PlayerArgument("target");

    public GetRoleCommand(LobbyRoleService roleService) {
        super("get");
        this.roleService = roleService;
//        setPermission(PERMISSION);
        target.setRequired(false);
        setArguments(target);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var targetInfo = execution.<PlayerArgumentInfo>getArgumentValue(target);
        Player targetPlayer = targetInfo == null ? null : targetInfo.getPlayer();
        if (targetPlayer == null) targetPlayer = execution.getSender().getPlayer();
        if (targetPlayer == null) {
            execution.getSender().sendMessage("Target not found");
            return;
        }

        SCPGamePlayer gamePlayer = targetPlayer.getBungeePlayer();
        var roles = roleService.getSortedRoles(gamePlayer).keySet();
        execution.getSender().sendMessage("%s's roles is: %s".formatted(targetPlayer.getName(), roles));
    }

}
