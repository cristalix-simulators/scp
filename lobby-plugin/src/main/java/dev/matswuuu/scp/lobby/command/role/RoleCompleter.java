package dev.matswuuu.scp.lobby.command.role;

import dev.matswuuu.scp.plugin.configuration.role.Role;
import dev.matswuuu.scp.plugin.configuration.role.RoleConfiguration;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.TabCompleter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;

@TabCompleter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RoleCompleter {

    RoleConfiguration roleConfiguration;

    @CompleterHandler
    public List<String> complete() {
        return roleConfiguration.getRoles().stream()
                .map(Role::getName)
                .toList();
    }

}
