package dev.matswuuu.scp.wada.top;

import dev.matswuuu.config.wada.topmenu.TopMenuCustomizer;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@RequiredArgsConstructor
public class PlayerFlexibleNpcInteractTopMenuEventListener implements Listener {

    private final TopMenuCustomizer topMenuCustomizer;

    @EventHandler
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        var npc = event.getNpc();
        if (!npc.hasMetadata("topMenu")) return;

        topMenuCustomizer.open(event.getPlayer());
    }

}
