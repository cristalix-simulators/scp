package dev.matswuuu.scp.admin;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.role.LobbyRoleService;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.util.SCPChannel;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class AdminService {

    private final LobbyRoleService roleService;
    private final IPermissionService permissionService;
    private final MessageService messageService;

    public AdminService(LobbyRoleService roleService,
                        IPermissionService permissionService,
                        MessageService messageService) {
        this.roleService = roleService;
        this.permissionService = permissionService;
        this.messageService = messageService;
    }

    public void openPanel(Player player) {
        var targetPlayers = player.hasPermission("scp.admin-panel")
                ? Bukkit.getOnlinePlayers() : List.of(player);
        var ids = targetPlayers.stream()
                .map(Entity::getUniqueId)
                .toList();

        permissionService.getPermissionContextList(ids)
                .thenAccept(list -> {
                    try {
                        var dataList = new ArrayList<PlayerGameData>();
                        for (var context : list) {
                            Player onlinePlayer = Bukkit.getPlayer(context.getId());
                            if (onlinePlayer == null) continue;

                            SCPGamePlayer gamePlayer = onlinePlayer.getBungeePlayer();
                            var availableRoles = roleService.getAvailableRoles(gamePlayer).stream()
                                    .map(Role::getName)
                                    .toList();
                            var allRoles = roleService.getInitialRoles().stream()
                                    .map(Role::getName)
                                    .toList();
                            var possibleRoles = roleService.getSortedRoles(gamePlayer);

                            var gameDataList = new ArrayList<RoleData>();
                            var roleDataMap = gamePlayer.getRoleDataMap();
                            for (var roleName : availableRoles) {
                                var role = roleService.getRole(roleName);
                                var roleData = roleDataMap.computeIfAbsent(roleName, _ -> new dev.matswuuu.scp.player.data.RoleData());
                                var data = RoleData.builder()
                                        .roleGroup(role.getGroup())
                                        .roleName(role.getName())
                                        .wins(roleData.getWins())
                                        .loses(roleData.getLoses())
                                        .draws(roleData.getDraws())
                                        .quits(roleData.getQuits())
                                        .build();
                                gameDataList.add(data);
                            }

                            var playerData = PlayerGameData.builder()
                                    .playerName(context.getUsername())
                                    .displayName(context.toDisplayName())
                                    .roleDataList(gameDataList)
                                    .availableRoles(allRoles)
                                    .possibleRoles(possibleRoles)
                                    .chosenRole(gamePlayer.getChosenRole())
                                    .chosenMap(gamePlayer.getChosenMap())
                                    .build();
                            dataList.add(playerData);
                        }

                        var payload = new AdminPanelOpenPayload(dataList);
                        messageService.send(player, SCPChannel.ADMIN_PANEL_OPEN, payload);
                    }catch (Exception e) {
                        e.printStackTrace();
                    }
                })
                .exceptionally(e -> {
                    log.error("Failed to open panel", e);
                    return null;
                });
    }

}
