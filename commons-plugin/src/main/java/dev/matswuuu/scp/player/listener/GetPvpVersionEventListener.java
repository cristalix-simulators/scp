package dev.matswuuu.scp.player.listener;

import net.diamondden.api.event.GetPvpVersionEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GetPvpVersionEventListener implements Listener {

    @EventHandler
    public void onGetPvpVersion(GetPvpVersionEvent event) {
        event.setPvp18(false);
    }

}
