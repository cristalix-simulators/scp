package dev.matswuuu.scp.lobby.plugin.listener.queue;

import dev.matswuuu.scp.lobby.plugin.entity.player.SCPGamePlayer;
import dev.matswuuu.scp.lobby.plugin.service.role.LobbyRoleService;
import dev.matswuuu.scp.plugin.service.role.RoleService;
import dev.matswuuu.sprukkit.library.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.library.util.player.GamePlayerUtil;
import dev.matswuuu.sprukkit.multiarena.event.queue.PlayerJoinQueueEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinQueueRoleEventListener
        implements BukkitEventListener<PlayerJoinQueueEvent> {

    LobbyRoleService roleService;

    @Override
    public void onEvent(PlayerJoinQueueEvent event) {
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(event.getPlayer());
        roleService.getChosenRole(gamePlayer);
    }

}
