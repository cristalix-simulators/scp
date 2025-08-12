package dev.matswuuu.scp.lobby.admin.listener;

import dev.matswuuu.scp.admin.PlayerGameData;
import dev.matswuuu.scp.lobby.admin.AdminService;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.role.LobbyRoleService;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.annotation.condition.ConditionalOnArenaMode;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.ArrayList;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractLobbyTestPanelItemEventListener
    implements BukkitEventListener<PlayerInteractEvent> {

    AdminService adminService;

    @Override
    public void onEvent(PlayerInteractEvent event) {
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;
        var item = event.getItem();
        if (item == null || !NBTUtils.hasKey(item, "test-panel")) return;

        adminService.openPanel(event.getPlayer());
    }

}
