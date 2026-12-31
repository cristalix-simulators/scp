package dev.matswuuu.scp.cosmetics.handler;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.CosmeticsHandler;
import dev.matswuuu.scp.cosmetics.particle.CosmeticsParticleService;
import dev.matswuuu.scp.player.SCPPlayer;

public class ParticleCosmeticsHandler implements CosmeticsHandler {

    private final CosmeticsParticleService particleService;

    public ParticleCosmeticsHandler(CosmeticsParticleService particleService) {
        this.particleService = particleService;
    }

    @Override
    public void onEquip(SCPPlayer player, CosmeticsType type, CosmeticsProperties properties) {
        particleService.addPlayer(player);
    }

    @Override
    public void onRemove(SCPPlayer player, CosmeticsType type) {
        particleService.removePlayer(player);
    }

}
