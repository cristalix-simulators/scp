package dev.matswuuu.scp.game.map.tunnel;

import dev.matswuuu.scp.game.game.GameService;
import dev.matswuuu.scp.game.map.tunnel.configuration.TunnelConfiguration;
import dev.matswuuu.scp.game.player.GameSessionPlayerService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.role.GameRoleService;
import dev.matswuuu.scp.game.role.reborn.RebornService;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

import java.util.Collections;

@EnableConfigurationProperties(TunnelConfiguration.class)
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TunnelService {

    GameRoleService roleService;
    GameService gameService;
    GameSessionPlayerService playerService;
    SCP207Manager scp207Manager;
    RebornService rebornService;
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

        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            rebornService.changeTiedEscapedProbability(scpPlayer);
        }

        scp207Manager.removeEffect(scpPlayer);
        scpPlayer.setRole(rebornRole);
        roleService.initializePlayerRole(scpPlayer);
        gameService.teleportToSpawn(scpPlayer);
        playerService.setNameTags(scpPlayer, Collections.emptyList());
        playerService.updateTagsFor(scpPlayer);
        scpPlayer.removeMetadata(SCPNBT.TIED_DATA);
    }

}
