package dev.matswuuu.scp.game.item.camouflage.listener;

import dev.matswuuu.scp.game.item.camouflage.CamouflageManager;
import dev.matswuuu.scp.plugin.item.event.item.weapon.PlayerShootEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerShootCamouflageDisableEventListener
        implements BukkitEventListener<PlayerShootEvent> {

    CamouflageManager camouflageManager;

    @Override
    public void onEvent(PlayerShootEvent event) {
        var scpPlayer = event.getGamePlayer();
        camouflageManager.disable(scpPlayer);
    }

}
