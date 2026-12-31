package dev.matswuuu.scp.role.command;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.role.configuration.RoleConfig;

import java.util.List;

public class RoleCompleter {

    private final ConfigSupplier<RoleConfig> roleConfig;

    public RoleCompleter(ConfigSupplier<RoleConfig> roleConfig) {
        this.roleConfig = roleConfig;
    }

    public List<String> complete() {
        return roleConfig.get().getRoles().stream()
                .map(Role::getName)
                .toList();
    }

}
