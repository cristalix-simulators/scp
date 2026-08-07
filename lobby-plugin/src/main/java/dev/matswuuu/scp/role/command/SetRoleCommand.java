package dev.matswuuu.scp.role.command;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.role.LobbyRoleService;
import org.bukkit.entity.Player;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.StringArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class SetRoleCommand extends BukkitCommand {

    public static final String PERMISSION = RoleCommand.PERMISSION + ".set";

    private final LobbyRoleService roleService;
    private final PlayerArgument target = new PlayerArgument("target");
    private final StringArgument role = new StringArgument("role");

    public SetRoleCommand(LobbyRoleService roleService, RoleCompleter roleCompleter) {
        super("set");
        this.roleService = roleService;
//        setPermission(PERMISSION);
        target.setRequired(false);
        role.setTabCompleter((sender, lastWord) -> roleCompleter.complete());
        setArguments(target, role);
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

        var roleName = execution.getArgumentValue(role);
        if (roleName.equals("null")) roleName = null;

        if (roleName != null && roleService.getRole(roleName) == null) {
            execution.getSender().sendMessage("Role %s not found".formatted(roleName));
        } else {
            SCPGamePlayer gamePlayer = targetPlayer.getBungeePlayer();
            gamePlayer.setChosenRole(roleName);
        }
    }

}
