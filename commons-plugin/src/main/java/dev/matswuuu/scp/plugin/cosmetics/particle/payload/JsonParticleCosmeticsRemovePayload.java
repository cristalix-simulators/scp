package dev.matswuuu.scp.plugin.cosmetics.particle.payload;

import dev.matswuuu.scp.cosmetics.particle.payload.ParticleCosmeticsRemovePayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;

@JsonPayload
public class JsonParticleCosmeticsRemovePayload extends ParticleCosmeticsRemovePayload {

    public JsonParticleCosmeticsRemovePayload(int playerId) {
        super(playerId);
    }

}
