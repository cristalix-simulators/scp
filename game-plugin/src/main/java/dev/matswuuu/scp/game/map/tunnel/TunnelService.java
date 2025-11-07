package dev.matswuuu.scp.game.map.tunnel;

import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.scp.game.map.tunnel.configuration.TunnelConfiguration;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.role.GameRoleService;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

@EnableConfigurationProperties(TunnelConfiguration.class)
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TunnelService {

    GameRoleService roleService;
    GameService gameService;
    TunnelConfiguration tunnelConfiguration;

    private Role getRebornRole(SCPSessionPlayer scpPlayer) {
        var roleName = scpPlayer.getRole().getSubgroup();

        String rebornRole;
        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            rebornRole = tunnelConfiguration.getTiedRebornRoles().get(roleName);
        } else {
            rebornRole = tunnelConfiguration.getRebornRoles().get(roleName);
        }

        return rebornRole == null ? null : roleService.getRole(rebornRole);
    }

    public void reborn(SCPSessionPlayer scpPlayer) {
        var rebornRole = getRebornRole(scpPlayer);
        if (rebornRole == null) return;

        scpPlayer.setRole(rebornRole);
        roleService.initializePlayerRole(scpPlayer);
        gameService.teleportToSpawn(scpPlayer);
    }

}
