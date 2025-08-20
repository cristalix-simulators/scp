package dev.matswuuu.scp.cosmetics.particle.listener;

import dev.matswuuu.scp.cosmetics.particle.CosmeticsParticleService;
import dev.matswuuu.scp.cosmetics.particle.payload.ParticleCosmeticsRemovePayload;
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
public class ParticleCosmeticsRemovePayloadListener
        implements PayloadListener<ParticleCosmeticsRemovePayload> {

    CosmeticsParticleService particleService;

    @Override
    public Class<ParticleCosmeticsRemovePayload> getObjectType() {
        return ParticleCosmeticsRemovePayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_PARTICLES_REMOVE;
    }

    @Override
    public void onMessageReceived(ParticleCosmeticsRemovePayload payload) {
        val entityId = payload.getEntityId();
        particleService.removeParticle(entityId);
    }

}
