package dev.matswuuu.sprukkit.permission.listener;

import dev.matswuuu.sprukkit.data.permission.TexturedGroup;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.player.PlayerLoginEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IPermissionService;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerLoginPermissionEventListener
        implements BukkitEventListener<PlayerLoginEvent> {

    IPermissionService permissionService;

    @Override
    public void onEvent(PlayerLoginEvent event) {
        var player = event.getPlayer();
        var playerId = player.getUniqueId();

        try {
            permissionService.getBestGroup(playerId).thenAccept(group -> {
                if (group instanceof TexturedGroup texturedGroup) {
                    var skin = texturedGroup.getSkin();
                    if (skin != null) PlayerUtil.setSkin(player, skin);
                    var cape = texturedGroup.getCape();
                    if (cape != null) PlayerUtil.setCape(player, cape);
                }
            });
        } catch (Exception e) {
            log.error("Exception during applying custom group", e);
            event.setResult(PlayerLoginEvent.Result.KICK_OTHER);
            event.setKickMessage("Failed to apply custom group");
        }
    }

}
