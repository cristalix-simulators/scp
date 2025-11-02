package dev.matswuuu.scp.lobby.target.listener;

import dev.matswuuu.guide.GuideService;
import dev.matswuuu.scp.lobby.guide.Guide;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.plugin.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerShootTargetEntityEventListener
        implements BukkitEventListener<PlayerShootEntityEvent> {

    GuideService guideService;

    @Override
    public void onEvent(PlayerShootEntityEvent event) {
        var target = event.getTarget();
        if (!NBTUtils.getBoolean(target, "target")) return;

        var gamePlayer = event.<SCPGamePlayer>getGamePlayer();
        guideService.completeRequirement(gamePlayer, Guide.SHOOT_TARGET, 1);
    }

}
