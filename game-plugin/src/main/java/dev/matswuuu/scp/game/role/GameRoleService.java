package dev.matswuuu.scp.game.role;

import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.configuration.role.Role;
import dev.matswuuu.scp.plugin.configuration.role.RoleConfiguration;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.diamondden.api.event.GetPvpVersionEvent;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;
import ru.cristalix.core.display.IDisplayService;

@Service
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

    private void teleportToSpawnLocation(Player player, Role role) {
        // todo: get role spawn loc and tp player there
    }

    public void initializePlayerRole(SCPSessionPlayer scpPlayer) {
        var player = scpPlayer.getPlayer();
        var role = scpPlayer.getRole();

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

        var playerInventory = player.getInventory();
        playerInventory.clear();
        for (var itemProperties : role.getInventory()) {
            // todo: get player inventory settings (position of each item) for this role and set items
            var itemId = itemProperties.getItemId();
            var amount = itemProperties.getAmount();
            var probability = itemProperties.getProbability();
            var v = RandomUtils.nextDouble(0, 1);
            if (v > probability) continue;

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

}
