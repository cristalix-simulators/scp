package dev.matswuuu.scp.player.listener;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.cosmetics.data.CosmeticsData;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.player.rejoin.RejoinService;
import dev.matswuuu.scp.role.RoleService;
import dev.matswuuu.scp.util.MetadataKey;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.multiarena.event.PlayerJoinArenaEvent;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.util.ProfileUtil;

import java.util.List;

@Slf4j
public class PlayerJoinArenaDataEventListener implements GameLifecycle, Listener {

    private final RoleService roleService;
    private final CosmeticsService cosmeticsService;
    private final RejoinService rejoinService;
    private final IPermissionService permissionService;

    public PlayerJoinArenaDataEventListener(RoleService roleService,
                                            CosmeticsService cosmeticsService,
                                            RejoinService rejoinService,
                                            IPermissionService permissionService) {
        this.roleService = roleService;
        this.cosmeticsService = cosmeticsService;
        this.rejoinService = rejoinService;
        this.permissionService = permissionService;
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        arena.getContext().subscribe(PlayerJoinArenaEvent.class, EventPriority.MONITOR, this::onJoin);
    }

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

    @SneakyThrows
    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        var profile = event.getPlayerProfile();
        var context = permissionService.getPermissionContext(profile.getId()).get();
        var priority = context.getBestGroup().getPriority();
        profile.setProperty(new ProfileProperty("group.priority", String.valueOf(priority)));
    }

    public void onJoin(PlayerJoinArenaEvent event) {
        if (!(event.getArena() instanceof GameSCPArena arena)) return;

        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        var playerProfile = player.getPlayerProfile();

        var scpPlayer = arena.getPlayersMap().get(playerId);
        if (scpPlayer == null) return; // If player is spectator

        var scp = scpPlayer.<SCPSessionPlayer>getBungeePlayer();

        rejoinService.rejoin(playerId);
        scp.setArena(arena);
        setRole(scp, playerProfile);
        setCosmetics(scp, playerProfile);
    }

}
