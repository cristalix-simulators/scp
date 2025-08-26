package dev.matswuuu.scp.game.role;

import com.google.common.collect.HashMultimap;
import dev.matswuuu.scp.game.map.configuration.scheme.SpawnPoint;
import dev.matswuuu.scp.game.map.configuration.structure.GameMap;
import dev.matswuuu.scp.game.map.configuration.structure.MapStructure;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.role.configuration.Model;
import dev.matswuuu.scp.plugin.role.configuration.PossibleRole;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.scp.plugin.role.configuration.RoleConfiguration;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.item.configuration.GameItem;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.scp.plugin.util.EntityUtil;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import gg.cristalix.wada.common.item.util.NbtUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.*;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Service;
import ru.cristalix.core.datasync.EntityDataParameters;
import ru.cristalix.core.datasync.EntityScaleData;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.p13n.BukkitP13nService;
import ru.cristalix.core.util.UtilEntity;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GameRoleService extends RoleService {

    ItemService itemService;
    IDisplayService displayService;

    public GameRoleService(RoleConfiguration roleConfiguration,
                           ItemService itemService,
                           IDisplayService displayService) {
        super(roleConfiguration);
        this.itemService = itemService;
        this.displayService = displayService;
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

        player.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(role.getDamage());
        player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(role.getHealth());
        player.setHealth(role.getHealth());
        player.setWalkSpeed(role.getWalkSpeed());
        displayService.sendMovementInput(scpPlayer.getId(), GameUtil.getMovementInput(role.getDisableMovements()));

        fillInventory(player, role.getInventory());
    }

    public void initializeRoles(Collection<SCPSessionPlayer> scpPlayers) {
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
                initializePlayerRole(scpPlayer);
                roleCounts.merge(currentRole.getName(), 1, Integer::sum);
                continue;
            }

            for (var preferredRole : scpPlayer.getAvailableRoles()) {
                var currentCount = roleCounts.getOrDefault(preferredRole, 0);
                var maxAllowed = roleLimits.getOrDefault(preferredRole, 0D);

                if (currentCount < maxAllowed) {
                    var role = getRole(preferredRole);
                    scpPlayer.setRole(role);
                    initializePlayerRole(scpPlayer);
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

}
