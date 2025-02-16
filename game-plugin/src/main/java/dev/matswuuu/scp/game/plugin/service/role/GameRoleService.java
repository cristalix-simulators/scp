package dev.matswuuu.scp.game.plugin.service.role;

import dev.matswuuu.scp.plugin.configuration.role.RoleConfiguration;
import dev.matswuuu.scp.plugin.service.role.RoleService;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class GameRoleService extends RoleService {

    public GameRoleService(RoleConfiguration roleConfiguration) {
        super(roleConfiguration);
    }

}
