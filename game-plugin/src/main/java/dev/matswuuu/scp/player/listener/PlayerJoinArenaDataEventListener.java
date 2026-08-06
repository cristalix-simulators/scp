package dev.matswuuu.scp.player.listener;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.reflect.TypeToken;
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
import java.util.logging.SocketHandler;

@Slf4j
public class PlayerJoinArenaDataEventListener implements Listener {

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

    private void setRole(SCPSessionPlayer scpPlayer, JsonObject playerMetadata) {
        var chosenRole = playerMetadata.get(MetadataKey.CHOSEN_ROLE);
        if (chosenRole == null) {
            JsonElement jsonRoles = playerMetadata.get(MetadataKey.ROLES);
            List<String> roles = GlobalSerializers.fromJson(jsonRoles.getAsString(),
                    TypeToken.getParameterized(List.class, String.class).getType());
            scpPlayer.setAvailableRoles(roles);
            log.info("Possible roles for {} are {}", scpPlayer.getId(), roles);
        } else {
            scpPlayer.setRole(roleService.getRole(chosenRole.getAsString()));
            log.info("Role for player {} is {}", scpPlayer.getId(), chosenRole);
        }
    }

    private void setCosmetics(SCPSessionPlayer scpPlayer, JsonObject playerMetadata) {
        var json = playerMetadata.get(MetadataKey.COSMETICS);
        var cosmetics = GlobalSerializers.fromJson(json, CosmeticsData.class);
        if (cosmetics == null) cosmetics = new CosmeticsData();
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

    @EventHandler
    public void onJoin(PlayerJoinArenaEvent event) {
        if (!(event.getArena() instanceof GameSCPArena arena)) return;

        var player = event.getPlayer();
        var playerId = player.getUniqueId();

        Object gamePlayer = arena.addPlayer(player);
        if (gamePlayer instanceof SCPSessionPlayer scpPlayer) {
            rejoinService.rejoin(playerId);
            scpPlayer.setArena(arena);
            JsonObject playerMetadata = arena.getPlayerMetadata().getOrDefault(playerId, new JsonObject());
            setRole(scpPlayer, playerMetadata);
            setCosmetics(scpPlayer, playerMetadata);
        }
    }

}
