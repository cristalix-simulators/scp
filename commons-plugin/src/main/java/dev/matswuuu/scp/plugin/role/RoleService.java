package dev.matswuuu.scp.plugin.role;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.HashBasedTable;
import dev.matswuuu.scp.plugin.configuration.role.Role;
import dev.matswuuu.scp.plugin.configuration.role.RoleConfiguration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.Collection;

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
