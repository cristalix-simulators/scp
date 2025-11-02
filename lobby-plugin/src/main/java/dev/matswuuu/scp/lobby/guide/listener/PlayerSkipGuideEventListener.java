package dev.matswuuu.scp.lobby.guide.listener;

import dev.matswuuu.guide.event.PlayerSkipGuideEvent;
import dev.matswuuu.scp.lobby.guide.SCPGuideService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerSkipGuideEventListener
        implements BukkitEventListener<PlayerSkipGuideEvent> {

    SCPGuideService scpGuideService;

    @Override
    public void onEvent(PlayerSkipGuideEvent event) {
        var player = event.getPlayer();
        scpGuideService.showDefault(player);
    }

}
