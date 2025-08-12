package dev.matswuuu.scp.game.item.camouflage;

import dev.matswuuu.scp.game.item.ItemCooldownService;
import dev.matswuuu.scp.game.item.camouflage.payload.CamouflageSelectionMenuOpenPayload;
import dev.matswuuu.scp.game.role.GameRoleService;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.NBTTagString;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CamouflageManager {

    private static final String CAMOUFLAGE_ENABLED = "camouflage-enabled";

    GameRoleService roleService;
    ItemCooldownService itemCooldownService;
    MessageService messageService;
    SchedulerService schedulerService;

    public void open(SCPPlayer player, ItemStack itemStack) {
        var roles = NBTUtils.getNbtTag(itemStack).getList(SCPNBT.CAMOUFLAGE_ROLES, 8).list.stream()
                .map(v -> ((NBTTagString) v).data)
                .map(roleService::getRole)
                .toList();
        var data = roles.stream()
                .map(role -> new CamouflageSelectionMenuOpenPayload.RoleData(role.getName(), role.getModel().path()))
                .toList();

        messageService.send(player.getPlayer(), SCPChannel.CAMOUFLAGE_SELECTION_OPEN, 
                new CamouflageSelectionMenuOpenPayload(data));
    }

    public void enable(SCPPlayer scpPlayer, Role role) {
        var player = scpPlayer.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        if (itemCooldownService.handle(scpPlayer, itemStack)) {
            NBTUtils.setBoolean(player, CAMOUFLAGE_ENABLED, true);
            roleService.setModel(player, role.getModel());
            var actionDuration = NBTUtils.getLong(itemStack, SCPNBT.ACTION_DURATION);
            schedulerService.runTaskLater(() -> disable(scpPlayer), actionDuration / 50);
        }
    }

    public void disable(SCPPlayer scpPlayer) {
        var player = scpPlayer.getPlayer();
        if (!NBTUtils.getBoolean(player, CAMOUFLAGE_ENABLED)) return;

        NBTUtils.setBoolean(player, CAMOUFLAGE_ENABLED, false);

        var role = scpPlayer.getRole();
        roleService.setModel(player, role.getModel());
    }

}
