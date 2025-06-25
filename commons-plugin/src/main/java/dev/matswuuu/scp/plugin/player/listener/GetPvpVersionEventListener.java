package dev.matswuuu.scp.plugin.player.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import net.diamondden.api.event.GetPvpVersionEvent;
import org.springframework.stereotype.Component;

@Component
public class GetPvpVersionEventListener implements BukkitEventListener<GetPvpVersionEvent> {

    @Override
    public void onEvent(GetPvpVersionEvent event) {
        event.setPvp18(false);
    }

}
