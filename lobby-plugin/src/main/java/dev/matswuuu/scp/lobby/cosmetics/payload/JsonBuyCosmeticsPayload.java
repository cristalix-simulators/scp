package dev.matswuuu.scp.lobby.cosmetics.payload;

import dev.matswuuu.scp.cosmetics.payload.BuyCosmeticsPayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;

@JsonPayload
public class JsonBuyCosmeticsPayload extends BuyCosmeticsPayload {

    public JsonBuyCosmeticsPayload(String itemName, String currency) {
        super(itemName, currency);
    }

}
