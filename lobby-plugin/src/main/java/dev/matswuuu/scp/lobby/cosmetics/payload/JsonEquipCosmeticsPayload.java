package dev.matswuuu.scp.lobby.cosmetics.payload;

import dev.matswuuu.scp.cosmetics.payload.EquipCosmeticsPayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;

@JsonPayload
public class JsonEquipCosmeticsPayload extends EquipCosmeticsPayload {

    public JsonEquipCosmeticsPayload(String itemName) {
        super(itemName);
    }

}
