package dev.matswuuu.scp.map.tunnel;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.player.GameSessionPlayerService;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.role.reborn.RebornService;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.world.BaseWorld;
import dev.matswuuu.world.zone.Cube;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import ru.cristalix.core.event.EventContext;

import java.util.Collections;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TunnelService implements GameLifecycle {

    GameRoleService roleService;
    GameSessionPlayerService playerService;
    SCP207Manager scp207Manager;
    RebornService rebornService;
    ConfigSupplier<MapConfig> mapConfig;

    private Role getRebornRole(SCPSessionPlayer scpPlayer) {
        var tunnelConfiguration = mapConfig.get().getTunnel();
        var roleName = scpPlayer.getRole().getSubgroup();

        String rebornRole;
        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            rebornRole = tunnelConfiguration.getTiedRebornRoles().get(roleName);
        } else {
            rebornRole = tunnelConfiguration.getRebornRoles().get(roleName);
        }

        return rebornRole == null ? null : roleService.getRole(rebornRole);
    }

    private void reborn(SCPSessionPlayer scpPlayer) {
        var rebornRole = getRebornRole(scpPlayer);
        if (rebornRole == null) return;

        log.info("Reborning player {} to {}", scpPlayer.getId(), rebornRole);

        if (scpPlayer.getStateMap().containsKey(PlayerState.TIED)) {
            rebornService.changeTiedEscapedProbability(scpPlayer);
        }

        scp207Manager.removeEffect(scpPlayer);
        scpPlayer.setRole(rebornRole);
        roleService.initializePlayerRole(scpPlayer);
        roleService.teleportToSpawn(scpPlayer);
        playerService.setNameTags(scpPlayer, Collections.emptyList());
        playerService.updateTagsFor(scpPlayer);
        scpPlayer.getStateMap().remove(PlayerState.TIED);
        scpPlayer.removeMetadata(SCPNBT.TIED_DATA);
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        BaseWorld map = arena.getMap();

        var tunnel = mapConfig.get().getTunnel();
        Cube tunnelZone = new Cube(
                "tunnel",
                "",
                new Location(map.getWorld(), tunnel.getPos1().getX(), tunnel.getPos1().getY(), tunnel.getPos1().getZ()),
                new Location(map.getWorld(), tunnel.getPos2().getX(), tunnel.getPos2().getY(), tunnel.getPos2().getZ())
        );
        context.every(20, _ -> {
            for (SCPSessionPlayer scpPlayer : arena.getSCPPlayers()) {
                Player player = scpPlayer.getPlayer();
                if (tunnelZone.contains(player)) {
                    reborn(scpPlayer);
                }
            }
        });
    }

}
