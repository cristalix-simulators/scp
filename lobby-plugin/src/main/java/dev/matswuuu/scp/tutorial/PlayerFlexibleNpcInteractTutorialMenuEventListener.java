package dev.matswuuu.scp.tutorial;

import dev.matswuuu.config.wada.topmenu.TopMenuCustomizer;
import dev.matswuuu.wada.WadaAddons;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@RequiredArgsConstructor
public class PlayerFlexibleNpcInteractTutorialMenuEventListener implements Listener {

    @EventHandler
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        var npc = event.getNpc();
        if (!npc.hasMetadata("tutorialMenu")) return;
        WadaAddons.get().getMenuManager().getTutorialMenu().openArchive(event.getPlayer());
    }

}
