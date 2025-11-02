package dev.matswuuu.scp.lobby.guide.listener;

import dev.matswuuu.guide.event.PlayerCompleteGuideStageEvent;
import dev.matswuuu.guide.event.PlayerSkipGuideEvent;
import dev.matswuuu.scp.lobby.guide.Guide;
import dev.matswuuu.scp.lobby.guide.SCPGuideService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerCompleteGuideStageLastEventListener
        implements BukkitEventListener<PlayerCompleteGuideStageEvent> {

    SCPGuideService scpGuideService;

    @Override
    public void onEvent(PlayerCompleteGuideStageEvent event) {
        var player = event.getPlayer();
        if (event.getStageName().equals(Guide.LAST)) {
            scpGuideService.showDefault(player);
        } else {
            scpGuideService.removeDefault(player);
        }
    }

}
