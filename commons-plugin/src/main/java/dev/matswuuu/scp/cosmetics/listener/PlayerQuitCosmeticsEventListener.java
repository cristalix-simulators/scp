package dev.matswuuu.scp.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.player.SCPPlayer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitCosmeticsEventListener implements Listener {

    CosmeticsService cosmeticsService;

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        SCPPlayer scpPlayer = event.getPlayer().<SCPPlayer>getBungeePlayer();
        cosmeticsService.handlePlayerLeft(scpPlayer);
    }

}
