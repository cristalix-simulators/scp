package dev.matswuuu.scp.player.listener;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.fasterxml.jackson.core.type.TypeReference;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.player.rejoin.RejoinService;
import dev.matswuuu.scp.plugin.cosmetics.CosmeticsService;
import dev.matswuuu.scp.plugin.cosmetics.data.CosmeticsData;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.scp.plugin.util.MetadataKey;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.player.PlayerJoinArenaEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.util.ProfileUtil;

import java.util.List;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinArenaDataEventListener
        implements BukkitEventListener<PlayerJoinArenaEvent> {

    RoleService roleService;
    CosmeticsService cosmeticsService;
    RejoinService rejoinService;

    private void setRole(SCPSessionPlayer scpPlayer, PlayerProfile profile) {
        var chosenRole = ProfileUtil.getProperties(profile, MetadataKey.CHOSEN_ROLE);
        if (chosenRole == null) {
            var jsonRoles = ProfileUtil.getProperties(profile, MetadataKey.ROLES);
            var roles = GlobalSerializers.<List<String>>fromJson(
                    jsonRoles, new TypeReference<List<String>>(){}.getType());
            scpPlayer.setAvailableRoles(roles);
            log.info("Possible roles for {} are {}", scpPlayer.getId(), roles);
        } else {
            scpPlayer.setRole(roleService.getRole(chosenRole));
            log.info("Role for player {} is {}", scpPlayer.getId(), chosenRole);
        }
    }

    private void setCosmetics(SCPSessionPlayer scpPlayer, PlayerProfile profile) {
        var json = ProfileUtil.getProperties(profile, MetadataKey.COSMETICS);
        var cosmetics = GlobalSerializers.fromJson(json, CosmeticsData.class);
        scpPlayer.setCosmetics(cosmetics);

        for (var itemName : cosmetics.getSelected().values()) {
            cosmeticsService.equipItem(scpPlayer, itemName);
        }
    }

    @Override
    public void onEvent(PlayerJoinArenaEvent event) {
        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        var playerProfile = player.getPlayerProfile();
        var arena = event.getArena();
        var scpPlayer = arena.<SCPSessionPlayer>getArenaPlayer(playerId);
        if (scpPlayer == null) return; // If player is spectator

        rejoinService.rejoin(playerId);

        scpPlayer.setArena((GameSCPArena) arena);
        setRole(scpPlayer, playerProfile);
        setCosmetics(scpPlayer, playerProfile);
    }

}
