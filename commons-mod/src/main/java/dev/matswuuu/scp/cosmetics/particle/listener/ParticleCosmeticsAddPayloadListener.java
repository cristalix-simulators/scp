package dev.matswuuu.scp.cosmetics.particle.listener;

import dev.matswuuu.scp.cosmetics.particle.CosmeticsParticleService;
import dev.matswuuu.scp.cosmetics.particle.payload.ParticleCosmeticsAddPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ParticleCosmeticsAddPayloadListener
        implements PayloadListener<ParticleCosmeticsAddPayload> {

    CosmeticsParticleService particleService;

    @Override
    public Class<ParticleCosmeticsAddPayload> getObjectType() {
        return ParticleCosmeticsAddPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_PARTICLES_ADD;
    }

    @Override
    public void onMessageReceived(ParticleCosmeticsAddPayload payload) {
        val entityId = payload.getEntityId();
        val particles = payload.getParticles();
        particleService.addParticle(entityId, particles);
    }

}
