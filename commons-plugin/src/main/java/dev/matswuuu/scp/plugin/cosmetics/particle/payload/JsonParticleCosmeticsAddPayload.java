package dev.matswuuu.scp.plugin.cosmetics.particle.payload;

import dev.matswuuu.scp.cosmetics.particle.payload.ParticleCosmeticsAddPayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;

import java.util.Set;

@JsonPayload
public class JsonParticleCosmeticsAddPayload extends ParticleCosmeticsAddPayload {

    public JsonParticleCosmeticsAddPayload(int playerId, Set<String> particles) {
        super(playerId, particles);
    }

}
