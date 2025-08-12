package dev.matswuuu.scp.game.item.camouflage.listener;

import dev.matswuuu.scp.game.item.camouflage.CamouflageManager;
import dev.matswuuu.scp.game.item.camouflage.payload.CamouflageSelectionChoosePayload;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CamouflageSelectionChooseRolePayloadListener
        implements PayloadListener<CamouflageSelectionChoosePayload> {

    SessionPlayerService playerService;
    RoleService roleService;
    CamouflageManager camouflageManager;

    @Override
    public String getChannel() {
        return SCPChannel.CAMOUFLAGE_SELECTION_CHOOSE;
    }

    @Override
    public void onMessage(Player player, CamouflageSelectionChoosePayload message) {
        var scpPlayer = playerService.getSessionPlayer(player);
        var roleName = message.getRoleName();
        var role = roleService.getRole(roleName);
        camouflageManager.enable(scpPlayer, role);
    }

}
