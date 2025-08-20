package dev.matswuuu.scp.lobby.cosmetics.payload;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.payload.OpenCosmeticsMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.UpdateCosmeticsMenuPayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.experimental.SuperBuilder;

import java.util.Map;
import java.util.Set;

@JsonPayload
public class JsonUpdateCosmeticsMenuPayload extends UpdateCosmeticsMenuPayload {

    public JsonUpdateCosmeticsMenuPayload(Set<String> purchased,
                                          Map<CosmeticsType, String> selected,
                                          Map<String, Integer> balanceMap) {
        super(purchased, selected, balanceMap);
    }

}
