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
import dev.matswuuu.scp.game.GameService;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.player.rejoin.RejoinService;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.role.RoleService;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.util.MetadataKey;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.display.messages.MovementInput;
import ru.cristalix.core.multiarena.ArenaStatus;
import ru.cristalix.core.multiarena.event.PlayerJoinArenaEvent;
import ru.cristalix.core.p13n.IBukkitP13nService;
import ru.cristalix.core.p13n.event.PlayerP13nLoadEvent;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.util.ProfileUtil;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.SocketHandler;

@Slf4j
public class PlayerJoinArenaDataEventListener implements Listener {

    private final GameService gameService;
    private final RoleService roleService;
    private final CosmeticsService cosmeticsService;
    private final RejoinService rejoinService;
    private final IPermissionService permissionService;
    private final IDisplayService displayService = IDisplayService.get();

    public PlayerJoinArenaDataEventListener(GameService gameService,
                                            RoleService roleService,
                                            CosmeticsService cosmeticsService,
                                            RejoinService rejoinService,
                                            IPermissionService permissionService) {
        this.gameService = gameService;
        this.roleService = roleService;
        this.cosmeticsService = cosmeticsService;
        this.rejoinService = rejoinService;
        this.permissionService = permissionService;
    }

    private void setRole(SCPSessionPlayer scpPlayer, JsonObject playerMetadata) {
        var chosenRole = playerMetadata.get(MetadataKey.CHOSEN_ROLE);
        if (chosenRole != null) {
            var roleName = chosenRole.getAsString();
            var role = roleService.getRole(roleName);
            if (role != null) {
                scpPlayer.setRole(role);
                log.info("Role for player {} is {}", scpPlayer.getId(), roleName);
                return;
            }
            log.warn("Unknown chosen role '{}' for player {}, falling back to possible roles",
                    roleName, scpPlayer.getId());
        }

        JsonElement jsonRoles = playerMetadata.get(MetadataKey.ROLES);
        if (jsonRoles == null) {
            kickWithoutRole(scpPlayer);
            return;
        }
        List<String> roles = GlobalSerializers.fromJson(jsonRoles.getAsString(),
                TypeToken.getParameterized(List.class, String.class).getType());
        if (roles == null || roles.isEmpty()) {
            kickWithoutRole(scpPlayer);
            return;
        }
        scpPlayer.setAvailableRoles(roles);
        log.info("Possible roles for {} are {}", scpPlayer.getId(), roles);
    }

    private void kickWithoutRole(SCPSessionPlayer scpPlayer) {
        scpPlayer.getPlayer().kickPlayer("Could not assign any role");
        log.error("Could not assign any role for player {}", scpPlayer.getId());
    }

    private JsonObject resolvePlayerMetadata(Player player, GameSCPArena arena, UUID playerId) {
        JsonObject metadata = arena.getPlayerMetadata().get(playerId);
        if (metadata != null && !metadata.isEmpty()) return metadata;

        var profile = player.getPlayerProfile();
        var fallback = new JsonObject();
        putIfPresent(fallback, profile, MetadataKey.CHOSEN_ROLE);
        putIfPresent(fallback, profile, MetadataKey.ROLES);
        putIfPresent(fallback, profile, MetadataKey.COSMETICS);
        return fallback;
    }

    private void putIfPresent(JsonObject target, PlayerProfile profile, String key) {
        var value = ProfileUtil.getProperties(profile, key);
        if (value != null) target.addProperty(key, value);
    }

    private void setCosmetics(SCPSessionPlayer scpPlayer, JsonObject playerMetadata) {
        var json = playerMetadata.get(MetadataKey.COSMETICS);
//        var cosmetics = GlobalSerializers.fromJson(json, CosmeticsData.class);
//        if (cosmetics == null) cosmetics = new CosmeticsData();
//        scpPlayer.setCosmetics(cosmetics);
//
//        for (var itemName : cosmetics.getSelected().values()) {
//            cosmeticsService.equipItem(scpPlayer, itemName);
//        }
    }

    @SneakyThrows
    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        var profile = event.getPlayerProfile();
        var context = permissionService.getPermissionContext(profile.getId()).get();
        var priority = context.getBestGroup().getPriority();
        profile.setProperty(new ProfileProperty("group.priority", String.valueOf(priority)));
    }

    private void freezePlayer(Player player) {
        var playerProfile = player.getPlayerProfile();
        if (playerProfile.hasProperty("teleportCause") || playerProfile.hasProperty("spectate")) return;

        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setNoDamageTicks(Integer.MAX_VALUE);
        player.setFlySpeed(0);

        var movementInput = MovementInput.builder()
                .allowForward(false)
                .allowBackwards(false)
                .allowLeft(false)
                .allowRight(false)
                .allowJumps(false)
                .allowShift(false)
                .allowSprint(false)
                .build();
        displayService.sendMovementInput(player.getUniqueId(), movementInput);
    }

    @EventHandler
    public void onJoin(PlayerJoinArenaEvent event) {
        if (!(event.getArena() instanceof GameSCPArena arena)) return;

        var player = event.getPlayer();
        freezePlayer(player);
        gameService.updateLoadingState(arena, Set.of(player));
        var playerId = player.getUniqueId();

        Object gamePlayer = arena.addPlayer(player);
        if (gamePlayer instanceof SCPSessionPlayer scpPlayer) {
            scpPlayer.setArena(arena);

            var rejoined = rejoinService.rejoin(playerId);
            if (rejoined != null) {
                return;
            }

            JsonObject playerMetadata = resolvePlayerMetadata(player, arena, playerId);
            setRole(scpPlayer, playerMetadata);
            setCosmetics(scpPlayer, playerMetadata);

            // Late join / post-expiry rejoin during a running match: the fresh
            // Bukkit entity has vanilla attributes (20 HP) and no role state.
            // initializePlayerRole is for match start (it wipes inventory), so
            // only re-apply per-entity role properties + health and unfreeze.
            var role = scpPlayer.getRole();
            if (arena.getStatus() == ArenaStatus.STARTED && role != null) {
                ((GameRoleService) roleService).restoreRoleAttributes(scpPlayer);
                player.setHealth(role.getHealth());

                player.setAllowFlight(false);
                player.setFlying(false);
                player.setNoDamageTicks(0);
                player.setFlySpeed(1);
                displayService.sendMovementInput(playerId,
                        GameUtil.getMovementInput(role.getDisableMovements()));
            }
        }

        if (arena.getStatus() == ArenaStatus.STARTED) {
            gameService.sendGameStarted(arena, Set.of(player));
        }
    }

    @EventHandler
    public void onP13nLoad(PlayerP13nLoadEvent event) {
        Player player = event.getPlayer();
        IBukkitP13nService.get().updatePossibilities(player, possibilities -> {
            possibilities.setCanUseMount(false);
        });
    }

}
