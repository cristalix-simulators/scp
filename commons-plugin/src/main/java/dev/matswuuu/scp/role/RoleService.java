package dev.matswuuu.scp.role;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.role.configuration.RoleConfig;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

public class RoleService {

    protected final ConfigSupplier<RoleConfig> roleConfig;

    public RoleService(ConfigSupplier<RoleConfig> roleConfig) {
        this.roleConfig = roleConfig;
    }

    public Set<Role> getInitialRoles() {
        return roleConfig.get().getPossibleRoles().stream()
                .flatMap(possibleRole -> possibleRole.roles().stream())
                .map(this::getRole)
                .collect(Collectors.toSet());
    }

    public Role getRole(String name) {
        return roleConfig.get().getRoles().stream()
                .filter(role -> role.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

}
