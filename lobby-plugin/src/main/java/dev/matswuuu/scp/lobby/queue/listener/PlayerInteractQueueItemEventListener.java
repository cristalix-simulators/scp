package dev.matswuuu.scp.lobby.queue.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.annotation.condition.ConditionalOnArenaMode;
import dev.matswuuu.sprukkit.multiarena.queue.QueueService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.transfer.ITransferService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractQueueItemEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    private static final String KEY = "game-selection";

    QueueService queueService;

    @Override
    public void onEvent(PlayerInteractEvent event) {
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        var value = NBTUtils.getString(event.getItem(), "scp", "");
        if (value.equals(KEY)) {
            var player = event.getPlayer();
            queueService.joinQueue(player.getUniqueId(), "SCP_NEW", "GAME", true);
        }
    }

}
