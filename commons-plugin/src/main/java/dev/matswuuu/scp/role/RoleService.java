package dev.matswuuu.scp.role;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.role.configuration.RoleConfig;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Collection;

public class RoleService {

    protected final ConfigSupplier<RoleConfig> roleConfig;

    public RoleService(ConfigSupplier<RoleConfig> roleConfig) {
        this.roleConfig = roleConfig;
    }

    public Collection<Role> getAllRoles() {
        return roleConfig.get().getRoles();
    }

    public Role getRole(String name) {
        return roleConfig.get().getRoles().stream()
                .filter(role -> role.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

}
