package dev.matswuuu.scp.lobby.listener.queue;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.role.LobbyRoleService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.queue.event.PlayerJoinQueueEvent;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinQueueGameDataEventListener
        implements BukkitEventListener<PlayerJoinQueueEvent> {

    LobbyRoleService roleService;

    @Override
    public void onEvent(PlayerJoinQueueEvent event) {
        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(player);
        var metadata = event.getTransferMetadata();

        var chosenRole = gamePlayer.getChosenRole();
        if (chosenRole == null) {
            var roles = roleService.getSortedRoles(gamePlayer).keySet();
            metadata.put("scp.roles", GlobalSerializers.toJson(roles));
        } else {
            metadata.put("scp.chosenRole", chosenRole);
        }

        var chosenMap = gamePlayer.getChosenMap();
        if (chosenMap != null) {
            metadata.put("scp.chosenMap", chosenMap);
        }
    }

}
