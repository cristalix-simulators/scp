package dev.matswuuu.scp.plugin.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.plugin.cosmetics.event.PlayerEquipCosmeticsEvent;
import dev.matswuuu.scp.plugin.cosmetics.particle.CosmeticsParticleService;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerEquipCosmeticsParticleEventListener
        implements BukkitEventListener<PlayerEquipCosmeticsEvent> {

    CosmeticsParticleService particleService;

    @Override
    public void onEvent(PlayerEquipCosmeticsEvent event) {
        if (event.getType() != CosmeticsType.PARTICLE) return;

        var player = event.getPlayer();
        var scpPlayer = player.<SCPPlayer>getBungeePlayer();
        particleService.addPlayer(scpPlayer);
    }

}
