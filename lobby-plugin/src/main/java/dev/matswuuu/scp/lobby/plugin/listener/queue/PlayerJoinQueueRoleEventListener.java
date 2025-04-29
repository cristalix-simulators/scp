package dev.matswuuu.scp.lobby.plugin.listener.queue;

import dev.matswuuu.scp.lobby.plugin.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.plugin.role.LobbyRoleService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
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
//        roleService.getChosenRole(gamePlayer);
    }

}
