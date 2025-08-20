package dev.matswuuu.scp.cosmetics.payload;

import dev.matswuuu.scp.cosmetics.CosmeticsCategory;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class LoadCosmeticsCategoryPayload {

    CosmeticsCategory category;
    Map<String, ? extends CosmeticsProperties> propertiesMap;

}
