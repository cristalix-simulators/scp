package dev.matswuuu.scp.lobby.listener.queue;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.role.LobbyRoleService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.queue.PlayerJoinQueueEvent;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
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
        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(player);
        var metadata = event.getTransferMetadata();
        var role = roleService.getChosenRole(gamePlayer);
        metadata.put("scp.role", role.getName());
    }

}
