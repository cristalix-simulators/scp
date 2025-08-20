package dev.matswuuu.scp.cosmetics;

import com.google.gson.JsonDeserializer;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.payload.LoadCosmeticsCategoryPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CosmeticsService implements Manager {

    @Override
    public void initialize() {
        JsonUtils.customize(gsonBuilder ->
            gsonBuilder.registerTypeAdapter(LoadCosmeticsCategoryPayload.class, (JsonDeserializer<LoadCosmeticsCategoryPayload>) (json, typeOfT, context) -> {
                val obj = json.getAsJsonObject();
                val category = context.<CosmeticsCategory>deserialize(obj.get("category"), CosmeticsCategory.class);
                val propertiesClass = category.getType().getPropertiesClass();
                val propertiesMap = new HashMap<String, dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties>();
                for (val e : obj.getAsJsonObject("propertiesMap").entrySet()) {
                    val itemName = e.getKey();
                    val properties = context.<CosmeticsProperties>deserialize(e.getValue(), propertiesClass);
                    propertiesMap.put(itemName, properties);
                }

                return new LoadCosmeticsCategoryPayload(category, propertiesMap);
            })
        );
    }
}
