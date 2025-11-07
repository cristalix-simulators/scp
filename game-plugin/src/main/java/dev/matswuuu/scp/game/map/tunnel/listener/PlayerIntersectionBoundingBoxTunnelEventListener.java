package dev.matswuuu.scp.game.map.tunnel.listener;

import dev.matswuuu.scp.game.map.tunnel.TunnelService;
import dev.matswuuu.scp.game.map.tunnel.configuration.TunnelConfiguration;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.game.world.event.PlayerIntersectionBoundingBoxEvent;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerIntersectionBoundingBoxTunnelEventListener
        implements BukkitEventListener<PlayerIntersectionBoundingBoxEvent> {

    TunnelService tunnelService;

    @Override
    public void onEvent(PlayerIntersectionBoundingBoxEvent event) {
        if (event.getState() != PlayerIntersectionBoundingBoxEvent.State.JOIN) return;
        if (!event.getId().contains(TunnelConfiguration.BOX_ID)) return;

        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getPlayer());
        tunnelService.reborn(scpPlayer);
    }

}
