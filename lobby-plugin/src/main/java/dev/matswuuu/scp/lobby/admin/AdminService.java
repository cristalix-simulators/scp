package dev.matswuuu.scp.lobby.admin;

import dev.matswuuu.scp.admin.AdminPanelOpenPayload;
import dev.matswuuu.scp.admin.RoleData;
import dev.matswuuu.scp.admin.PlayerGameData;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.role.LobbyRoleService;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AdminService {

    LobbyRoleService roleService;
    IPermissionService permissionService;
    MessageService messageService;

    public void openPanel(Player player) {
        var targetPlayers = player.hasPermission("scp.admin-panel") ? Bukkit.getOnlinePlayers() : List.of(player);
        var ids = targetPlayers.stream()
                .map(Entity::getUniqueId)
                .toList();

        permissionService.getPermissionContextList(ids).thenAccept(list -> {
            var dataList = new ArrayList<PlayerGameData>();
            for (var context : list) {
                var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(context.getId());
                var availableRoles = roleService.getAvailableRoles(gamePlayer).stream()
                        .map(Role::getName)
                        .toList();
                var possibleRoles = roleService.getSortedRoles(gamePlayer);

                var gameDataList = new ArrayList<RoleData>();
                var roleDataMap = gamePlayer.getRoleDataMap();
                for (var roleName : availableRoles) {
                    var role = roleService.getRole(roleName);
                    var roleData = roleDataMap.computeIfAbsent(roleName, _ -> new dev.matswuuu.scp.lobby.player.data.RoleData());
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
                        .availableRoles(availableRoles)
                        .possibleRoles(possibleRoles)
                        .chosenRole(gamePlayer.getChosenRole())
                        .chosenMap(gamePlayer.getChosenMap())
                        .build();
                dataList.add(playerData);
            }

            var payload = new AdminPanelOpenPayload(dataList);
            messageService.send(player, SCPChannel.ADMIN_PANEL_OPEN, payload, JsonMessageSerializer.class);
        }).exceptionally(e -> {
            log.error("Failed to open panel", e);
            return null;
        });
    }

}
