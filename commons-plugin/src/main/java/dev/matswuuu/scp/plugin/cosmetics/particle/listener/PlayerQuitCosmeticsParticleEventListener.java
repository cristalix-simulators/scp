package dev.matswuuu.scp.plugin.cosmetics.particle.listener;

import dev.matswuuu.scp.plugin.cosmetics.particle.CosmeticsParticleService;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitCosmeticsParticleEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    CosmeticsParticleService particleService;

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var scpPlayer = player.<SCPPlayer>getBungeePlayer();
        particleService.removePlayer(scpPlayer);
    }

}
