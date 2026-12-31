package dev.matswuuu.scp.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.player.SCPPlayer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitCosmeticsEventListener implements Listener {

    private final CosmeticsService cosmeticsService;

    public PlayerQuitCosmeticsEventListener(CosmeticsService cosmeticsService) {
        this.cosmeticsService = cosmeticsService;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        SCPPlayer scpPlayer = event.getPlayer().getBungeePlayer();
        if (scpPlayer != null) {
            cosmeticsService.handlePlayerLeft(scpPlayer);
        }
    }

}
