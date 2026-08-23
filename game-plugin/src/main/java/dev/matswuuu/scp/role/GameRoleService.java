package dev.matswuuu.scp.role;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.chat.GameChatService;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.util.CollectionRandomUtils;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.role.configuration.Model;
import dev.matswuuu.scp.role.configuration.RoleConfig;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.config.GameItem;
import dev.matswuuu.scp.item.limit.ItemLimitService;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.util.ItemUtil;
import dev.matswuuu.scp.util.NBTUtils;
import dev.matswuuu.scp.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import com.destroystokyo.paper.profile.CraftPlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import ru.cristalix.core.datasync.EntityDataParameters;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.*;

@Slf4j
public class GameRoleService extends RoleService implements PlayerGameLifecycle {

    private final List<RoleSpawnLocationProvider> spawnLocationProviders = new ArrayList<>();
    private final ItemService itemService;
    private final GameChatService chatService;
    private final IDisplayService displayService;
    private final ItemLimitService itemLimitService;
    private final IPermissionService permissionService;

    public GameRoleService(ConfigSupplier<RoleConfig> roleConfig,
                           ItemService itemService,
                           GameChatService chatService,
                           IDisplayService displayService,
                           ItemLimitService itemLimitService,
                           IPermissionService permissionService) {
        super(roleConfig);
        this.itemService = itemService;
        this.chatService = chatService;
        this.displayService = displayService;
        this.itemLimitService = itemLimitService;
        this.permissionService = permissionService;
    }

    public void registerLocationProvider(RoleSpawnLocationProvider provider) {
        spawnLocationProviders.add(provider);
        spawnLocationProviders.sort(Comparator.comparingInt(RoleSpawnLocationProvider::getOrder));
    }

    public void setModel(Player player, Model model) {
        if (model == null) return; // Keep default player skin
        var path = model.path();

        var scale = model.entityScale();
        if (scale != null) {
            var entityPlayer = PlayerUtil.getEntity(player);
            entityPlayer.getDataWatcher().register(EntityDataParameters.SCALE_DATA, scale);
        }

        if (path.endsWith(".png")) {
            PlayerUtil.setSkin(player, path);
        } else if (path.endsWith(".model")) {
            NBTUtils.setString(player, "bedrockModel2", path);
        }

        player.updateProfile();
    }

    // todo: get player inventory settings (position of each item) for this role and set items
    private void fillInventory(Player player, List<GameItem> items) {
        var playerInventory = player.getInventory();
        playerInventory.clear();
        for (var itemProperties : items) {
            var itemId = itemProperties.getItemId();
            var amount = itemProperties.getAmount();
            var probability = itemProperties.getProbability();
            if (RandomUtils.nextDouble(0, 1) > probability) continue;

            var itemStack = itemService.getItemStack(itemId);

            var amountLeft = amount;
            while (amountLeft > 0) {
                var stackSize = Math.min(amountLeft, 64);
                var stackClone = itemStack.clone();
                stackClone.setAmount(stackSize);
                var leftover = itemLimitService.addItem(player, stackClone, false);
                var added = stackSize - leftover.getAmount();
                if (added <= 0) break;

                amountLeft -= added;
            }
        }
    }

    public void initializePlayerRole(SCPSessionPlayer scpPlayer) {
        var player = scpPlayer.getPlayer();
        var role = scpPlayer.getRole();

        setModel(player, role.getModel());

        var stateMap = scpPlayer.getStateMap();
        stateMap.clear();
        for (var state : role.getStates()) {
            stateMap.put(state, Long.MAX_VALUE);
        }

        NBTUtils.setBoolean(player, SCPNBT.UNLIMITED_STAMINA,
                role.getStates().contains(PlayerState.UNLIMITED_STAMINA));

        player.setNoDamageTicks(0);
        player.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(role.getDamage());
        player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(role.getHealth());
        player.setHealth(role.getHealth());
        scpPlayer.setWalkSpeed(role.getWalkSpeed());
        displayService.sendMovementInput(scpPlayer.getId(), GameUtil.getMovementInput(role.getDisableMovements()));

        fillInventory(player, role.getInventory());
        if (role.isUsePlayerHead()) {
            equipPlayerHead(scpPlayer);
        }
        chatService.initializeChats(scpPlayer);
    }

    private void equipPlayerHead(SCPSessionPlayer scpPlayer) {
        permissionService.getPermissionContext(scpPlayer.getId())
                .thenAcceptAsync(context -> {
                    var skinUrl = context.getTextures().get("skinURL");
                    if (skinUrl == null) return;

                    var player = scpPlayer.getPlayer();
                    if (player == null || !player.isOnline()) return;

                    var profile = new CraftPlayerProfile(context.getId(), context.getRawUsername());
                    profile.setProperty(new ProfileProperty("skinURL", skinUrl));
                    var skinDigest = context.getTextures().get("skinDigest");
                    if (skinDigest != null) {
                        profile.setProperty(new ProfileProperty("skinDigest", skinDigest));
                    }

                    var head = ItemUtil.createPlayerHead(profile);
                    head = NBTUtils.setBoolean(head, SCPNBT.CAN_BE_DROPPED, false);
                    player.getInventory().setHelmet(head);
                }, MinecraftServer.SERVER::postToMainThread);
    }

    public void assignRoles(Collection<SCPSessionPlayer> scpPlayers) {
        var totalPlayers = scpPlayers.size();

        var roleLimits = new HashMap<String, Double>();
        for (var possibleRole : roleConfig.get().getPossibleRoles()) {
            var limit = Math.ceil(possibleRole.percent() * totalPlayers);
            for (var role : possibleRole.roles()) {
                roleLimits.put(role, limit);
            }
        }

        var roleCounts = new HashMap<String, Integer>();
        for (var scpPlayer : scpPlayers) {
            var currentRole = scpPlayer.getRole();
            if (currentRole != null) {
                roleCounts.merge(currentRole.getName(), 1, Integer::sum);
                continue;
            }

            for (var preferredRole : scpPlayer.getAvailableRoles()) {
                var currentCount = roleCounts.getOrDefault(preferredRole, 0);
                var maxAllowed = roleLimits.getOrDefault(preferredRole, 0D);

                if (currentCount < maxAllowed) {
                    var role = getRole(preferredRole);
                    scpPlayer.setRole(role);
                    log.info("Assign role '{}' to '{}'", preferredRole, scpPlayer.getId());
                    roleCounts.put(preferredRole, currentCount + 1);
                    break;
                }
            }

            if (scpPlayer.getRole() == null) {
                scpPlayer.getPlayer().kickPlayer("Could not assign any role");
                log.error("Could not assign any role for player {}, possible roles {}",
                        scpPlayer.getId(), scpPlayer.getAvailableRoles());
            }
        }
    }

    public void teleportToSpawn(GameSCPArena arena, SCPSessionPlayer scpPlayer) {
        var role = scpPlayer.getRole();
        var locations = spawnLocationProviders.stream()
                .map(provider -> provider.getSpawnLocations(arena, role))
                .filter(v -> !v.isEmpty())
                .findFirst()
                .orElse(Collections.emptyList());
//        if (locations.isEmpty()) {
//            log.warn("No spawn locations found for role {}", role.getSubgroup());
//            return;
//        }
//
//        var location = CollectionRandomUtils.getRandomElement(locations);
//        // Fix spawning on roof
//        Player player = scpPlayer.getPlayer();
//        player.setInvulnerableTicks(10);
//        for (int i = 0; i < 3; i++) {
//            player.teleport(location);
//        }
//        log.info("Teleporting player to spawn location. playerId={}, roleName={}, location={}, allLocations={}",
//                scpPlayer.getId(), role.getName(), location.toVector(), locations.stream().map(Location::toVector).toList());

        t(arena, scpPlayer.getPlayer(), new ArrayList<>(locations), 0);
    }

    private void t(GameSCPArena arena, Player player, List<Location> locations, int i) {
        if (i >= locations.size()) return;
        player.teleport(locations.get(i));
        System.out.println(locations.get(i));
        arena.getContext().after(60, _ -> t(arena, player, locations, i + 1));
    }

    public void teleportToSpawn(SCPSessionPlayer scpPlayer) {
        var arena = scpPlayer.getArena();
        teleportToSpawn(arena, scpPlayer);
    }

    public void teleportToSpawn(GameSCPArena arena, Collection<SCPSessionPlayer> players) {
        for (var scpPlayer : players) {
            teleportToSpawn(arena, scpPlayer);
        }
    }

    @Override
    public void onPlayerJoin(SCPSessionPlayer player, GameSCPArena arena) {
        var players = arena.<SCPSessionPlayer>getSCPPlayers();
        assignRoles(players);
    }

}
