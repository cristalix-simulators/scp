package dev.matswuuu.scp.plugin.role;

import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.scp.plugin.role.configuration.RoleConfiguration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
public class RoleService {

    RoleConfiguration roleConfiguration;

    public Role getRole(String name) {
        return roleConfiguration.getRoles().stream()
                .filter(role -> role.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

}
