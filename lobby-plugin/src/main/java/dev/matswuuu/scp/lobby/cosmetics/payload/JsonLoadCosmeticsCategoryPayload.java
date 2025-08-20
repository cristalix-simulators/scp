package dev.matswuuu.scp.lobby.cosmetics.payload;

import dev.matswuuu.scp.cosmetics.CosmeticsCategory;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.payload.LoadCosmeticsCategoryPayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;

import java.util.Map;

@JsonPayload
public class JsonLoadCosmeticsCategoryPayload extends LoadCosmeticsCategoryPayload {

    public JsonLoadCosmeticsCategoryPayload(CosmeticsCategory category,
                                            Map<String, ? extends CosmeticsProperties> propertiesMap) {
        super(category, propertiesMap);
    }

}
