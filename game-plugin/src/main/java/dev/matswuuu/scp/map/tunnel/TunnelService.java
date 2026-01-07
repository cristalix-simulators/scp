package dev.matswuuu.scp.map.tunnel;

import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.map.tunnel.configuration.TunnelConfiguration;
import dev.matswuuu.scp.player.GameSessionPlayerService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.role.reborn.RebornService;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Slf4j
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

        log.info("Reborning player {} to {}", scpPlayer.getId(), rebornRole);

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
