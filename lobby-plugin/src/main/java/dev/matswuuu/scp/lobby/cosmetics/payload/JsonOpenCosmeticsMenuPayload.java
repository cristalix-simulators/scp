package dev.matswuuu.scp.lobby.cosmetics.payload;

import dev.matswuuu.scp.cosmetics.CosmeticsCategory;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.Currency;
import dev.matswuuu.scp.cosmetics.payload.OpenCosmeticsMenuPayload;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Data;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;
import java.util.Set;

@JsonPayload
public class JsonOpenCosmeticsMenuPayload extends OpenCosmeticsMenuPayload {

    public JsonOpenCosmeticsMenuPayload(Map<String, Currency> currencyMap,
                                        List<String> categoryNames) {
        super(currencyMap, categoryNames);
    }

}
