package dev.matswuuu.scp.lobby.queue.listener;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.role.LobbyRoleService;
import dev.matswuuu.scp.plugin.util.MetadataKey;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.queue.QueueService;
import dev.matswuuu.sprukkit.multiarena.queue.event.PlayerJoinQueueEvent;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.util.ProfileUtil;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinTargetQueueEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    QueueService queueService;

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var profile = player.getPlayerProfile();
        var targetName = ProfileUtil.getProperties(profile, MetadataKey.TARGET_QUEUE_NAME);
        var targetType = ProfileUtil.getProperties(profile, MetadataKey.TARGET_QUEUE_TYPE);
        if (targetName != null && targetType != null) {
            log.info("{} Joining target queue {}:{}", player.getName(), targetName, targetType);
            queueService.joinQueue(player.getUniqueId(), targetName, targetType, true);
        }
    }

}
