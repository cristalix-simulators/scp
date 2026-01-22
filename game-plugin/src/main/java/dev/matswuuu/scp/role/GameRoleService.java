package dev.matswuuu.scp.role;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.chat.GameChatService;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.plugin.map.structure.GameMap;
import dev.matswuuu.scp.plugin.util.CollectionRandomUtils;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.plugin.role.configuration.Model;
import dev.matswuuu.scp.plugin.role.configuration.RoleConfiguration;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.item.configuration.GameItem;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Service;
import ru.cristalix.core.datasync.EntityDataParameters;
import ru.cristalix.core.display.IDisplayService;

import java.util.*;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GameRoleService extends RoleService implements PlayerGameLifecycle {

    ItemService itemService;
    GameChatService chatService;
    IDisplayService displayService;
    List<RoleSpawnLocationProvider> spawnLocationProviders;

    public GameRoleService(RoleConfiguration roleConfiguration,
                           ItemService itemService,
                           GameChatService chatService,
                           IDisplayService displayService,
                           List<RoleSpawnLocationProvider> spawnLocationProviders) {
        super(roleConfiguration);
        this.itemService = itemService;
        this.chatService = chatService;
        this.displayService = displayService;
        this.spawnLocationProviders = spawnLocationProviders.stream()
                .sorted(Comparator.comparingInt(Ordered::getOrder))
                .toList();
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
            player.updateProfile();
        }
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
                playerInventory.addItem(stackClone);
                amountLeft -= stackSize;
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

        player.setNoDamageTicks(0);
        player.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(role.getDamage());
        player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(role.getHealth());
        player.setHealth(role.getHealth());
        scpPlayer.setWalkSpeed(role.getWalkSpeed());
        displayService.sendMovementInput(scpPlayer.getId(), GameUtil.getMovementInput(role.getDisableMovements()));

        fillInventory(player, role.getInventory());
        chatService.initializeChats(scpPlayer);
    }

    public void assignRoles(Collection<SCPSessionPlayer> scpPlayers) {
        var totalPlayers = scpPlayers.size();

        var roleLimits = new HashMap<String, Double>();
        for (var possibleRole : roleConfiguration.getPossibleRoles()) {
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
                log.error("Could not assign any role for player {}, possible roles {}",
                        scpPlayer.getId(), scpPlayer.getAvailableRoles());
            }
        }
    }

    public void teleportToSpawn(GameSCPArena arena, SCPSessionPlayer scpPlayer) {
        var role = scpPlayer.getRole();
        var roleName = role.getSubgroup();

        var locations = spawnLocationProviders.stream()
                .map(provider -> provider.getSpawnLocations(arena, role))
                .takeWhile(Collection::isEmpty)
                .findFirst()
                .orElse(Collections.emptyList());
        if (locations.isEmpty()) {
            log.warn("No spawn locations found for role {}", roleName);
            return;
        }

        var location = CollectionRandomUtils.getRandomElement(locations);
        scpPlayer.getPlayer().teleport(location);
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
        var players = arena.<SCPSessionPlayer>getArenaPlayers();
        assignRoles(players);
    }

}
