package dev.matswuuu.scp.role;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.chat.GameChatService;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.util.CollectionRandomUtils;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.role.configuration.Model;
import dev.matswuuu.scp.role.configuration.PossibleRole;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.role.configuration.RoleConfig;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.player.SCPPlayer;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.config.GameItem;
import dev.matswuuu.scp.item.limit.ItemLimitService;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.util.ItemUtil;
import dev.matswuuu.scp.util.NBTUtils;
import dev.matswuuu.scp.util.PlayerUtil;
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

    /**
     * Запас на погрешность double при вычислении квот (0.15 * 20 = 3.000...4)
     */
    private static final double QUOTA_EPSILON = 1e-9;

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

    /**
     * Re-applies per-entity role properties that are lost when the Bukkit
     * {@link Player} instance is recreated on re-login (attributes, model,
     * NBT flags, walk speed, stamina, chats). Unlike {@link #initializePlayerRole}, it does
     * NOT touch inventory, state map or health value, so it is safe
     * to call on rejoin where those are restored separately.
     */
    public void restoreRoleAttributes(SCPSessionPlayer scpPlayer) {
        var player = scpPlayer.getPlayer();
        var role = scpPlayer.getRole();
        if (player == null || role == null) return;

        setModel(player, role.getModel());

        NBTUtils.setBoolean(player, SCPNBT.UNLIMITED_STAMINA,
                role.getStates().contains(PlayerState.UNLIMITED_STAMINA));

        player.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(role.getDamage());
        player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(role.getHealth());
        scpPlayer.setWalkSpeed(role.getWalkSpeed());
        // Fresh entities have no STAMINA tag (client shows empty bar and blocks
        // sprint while it holds a stale 0); sync immediately instead of waiting
        // for the periodic StaminaService sync.
        scpPlayer.setStamina(SCPPlayer.MAX_STAMINA);
        // New Bukkit Player entity after re-login has no multichat membership,
        // so re-add role chats (HUMAN/SCP). Without this they disappear after rejoin.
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
        var possibleRoles = roleConfig.get().getPossibleRoles();

        var rolesByEntry = new HashMap<PossibleRole, List<Role>>();
        var entryByRoleName = new HashMap<String, PossibleRole>();
        for (var entry : possibleRoles) {
            var roles = entry.getRoles().stream()
                    .map(this::getRole)
                    .filter(Objects::nonNull)
                    .toList();
            rolesByEntry.put(entry, roles);
            for (var role : roles) {
                entryByRoleName.putIfAbsent(role.getName(), entry);
            }
        }

        // Base quotas are floored; the overflow pool absorbs every fractional leftover
        var overflowEntry = findOverflowEntry(possibleRoles);
        var remaining = new HashMap<PossibleRole, Integer>();
        var flooredSlots = 0;
        for (var entry : possibleRoles) {
            if (entry == overflowEntry) continue;
            var quota = (int) Math.floor(entry.getPercent() * totalPlayers + QUOTA_EPSILON);
            remaining.put(entry, quota);
            flooredSlots += quota;
        }
        if (overflowEntry != null) {
            remaining.put(overflowEntry, Math.max(0, totalPlayers - flooredSlots));
        }

        var quotas = new ArrayList<String>();
        remaining.forEach((entry, slots) -> quotas.add("%.0f%%=%d".formatted(entry.getPercent() * 100, slots)));
        log.info("Role quotas for {} players: {}", totalPlayers, quotas);

        var rolesBySubgroup = new HashMap<String, List<Role>>();
        for (var role : roleConfig.get().getRoles()) {
            rolesBySubgroup.computeIfAbsent(role.getSubgroup(), _ -> new ArrayList<>()).add(role);
        }

        // Roles granted before distribution (e.g. chosen ones) consume their pool's slots
        for (var scpPlayer : scpPlayers) {
            var currentRole = scpPlayer.getRole();
            if (currentRole == null) continue;
            var entry = entryByRoleName.get(currentRole.getName());
            if (entry != null) {
                remaining.merge(entry, -1, Integer::sum);
            }
        }

        for (var scpPlayer : scpPlayers) {
            if (scpPlayer.getRole() != null) continue;

            for (var preferredRole : scpPlayer.getAvailableRoles()) {
                var candidates = findCandidateRoles(preferredRole, rolesBySubgroup);
                candidates.removeIf(role -> remainingSlots(role, entryByRoleName, remaining) <= 0);
                if (candidates.isEmpty()) continue;

                var role = CollectionRandomUtils.getRandomElement(candidates);
                scpPlayer.setRole(role);
                log.info("Assign role '{}' to '{}' (preferred '{}')",
                        role.getName(), scpPlayer.getId(), preferredRole);
                remaining.merge(entryByRoleName.get(role.getName()), -1, Integer::sum);
                break;
            }

            // Preferences exhausted: leftover players fall back to the overflow group
            if (scpPlayer.getRole() == null && overflowEntry != null
                    && remaining.getOrDefault(overflowEntry, 0) > 0) {
                var fallbackCandidates = rolesByEntry.getOrDefault(overflowEntry, Collections.emptyList());
                if (!fallbackCandidates.isEmpty()) {
                    var role = CollectionRandomUtils.getRandomElement(fallbackCandidates);
                    scpPlayer.setRole(role);
                    log.info("Assign fallback role '{}' to '{}' (preferences exhausted)",
                            role.getName(), scpPlayer.getId());
                    remaining.merge(overflowEntry, -1, Integer::sum);
                }
            }

            if (scpPlayer.getRole() == null) {
                scpPlayer.getPlayer().kickPlayer("Could not assign any role");
                log.error("Could not assign any role for player {}, possible roles {}",
                        scpPlayer.getId(), scpPlayer.getAvailableRoles());
            }
        }
    }

    /**
     * Пул, в который уходят "лишние" слоты при дробных процентах:
     * явный флаг из конфига → группа SCP → самый большой процент.
     */
    private PossibleRole findOverflowEntry(Collection<PossibleRole> possibleRoles) {
        return possibleRoles.stream()
                .filter(PossibleRole::isOverflowTarget)
                .findFirst()
                .or(() -> possibleRoles.stream()
                        .filter(this::isScpEntry)
                        .findFirst())
                .orElseGet(() -> possibleRoles.stream()
                        .max(Comparator.comparingDouble(PossibleRole::getPercent))
                        .orElse(null));
    }

    private boolean isScpEntry(PossibleRole entry) {
        return entry.getRoles().stream()
                .map(this::getRole)
                .anyMatch(role -> role != null && GameClass.SCP.equals(role.getGroup()));
    }

    private int remainingSlots(Role role,
                               Map<String, PossibleRole> entryByRoleName,
                               Map<PossibleRole, Integer> remaining) {
        var entry = entryByRoleName.get(role.getName());
        return entry == null ? 0 : remaining.getOrDefault(entry, 0);
    }

    private List<Role> findCandidateRoles(String preferredNameOrSubgroup, Map<String, List<Role>> rolesBySubgroup) {
        var candidates = new ArrayList<>(rolesBySubgroup.getOrDefault(preferredNameOrSubgroup, Collections.emptyList()));
        var exact = getRole(preferredNameOrSubgroup);
        if (exact != null && !candidates.contains(exact)) {
            candidates.add(exact);
        }
        return candidates;
    }

    public void teleportToSpawn(GameSCPArena arena, SCPSessionPlayer scpPlayer) {
        var role = scpPlayer.getRole();
        var locations = spawnLocationProviders.stream()
                .map(provider -> provider.getSpawnLocations(arena, role))
                .filter(v -> !v.isEmpty())
                .findFirst()
                .orElse(Collections.emptyList());
        if (locations.isEmpty()) {
            log.warn("No spawn locations found for role {}", role.getSubgroup());
            return;
        }

        var location = CollectionRandomUtils.getRandomElement(locations);
        // Fix spawning on roof
        Player player = scpPlayer.getPlayer();
        player.setInvulnerableTicks(20);
        for (int i = 0; i < 3; i++) {
            player.teleport(location);
        }
        log.info("Teleporting player to spawn location. playerId={}, roleName={}, location={}, allLocations={}",
                scpPlayer.getId(), role.getName(), location.toVector(), locations.stream().map(Location::toVector).toList());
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
