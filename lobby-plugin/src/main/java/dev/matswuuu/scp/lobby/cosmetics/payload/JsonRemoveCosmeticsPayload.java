package dev.matswuuu.scp.lobby.cosmetics.payload;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.payload.EquipCosmeticsPayload;
import dev.matswuuu.scp.cosmetics.payload.RemoveCosmeticsPayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;

@JsonPayload
public class JsonRemoveCosmeticsPayload extends RemoveCosmeticsPayload {

    public JsonRemoveCosmeticsPayload(CosmeticsType type) {
        super(type);
    }

}
