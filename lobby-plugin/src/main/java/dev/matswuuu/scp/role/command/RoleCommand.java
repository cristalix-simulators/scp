package dev.matswuuu.scp.role.command;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.role.LobbyRoleService;
import dev.matswuuu.scp.role.configuration.RoleConfig;
import ru.cristalix.core.commander.BukkitCommand;

public class RoleCommand extends BukkitCommand {

    public static final String PERMISSION = "scp.role";

    public RoleCommand(LobbyRoleService roleService, ConfigSupplier<RoleConfig> roleConfig) {
        super("role");
//        setPermission(PERMISSION);
        RoleCompleter roleCompleter = new RoleCompleter(roleConfig);
        addSubCommand(new GetRoleCommand(roleService));
        addSubCommand(new SetRoleCommand(roleService, roleCompleter));
    }

}
