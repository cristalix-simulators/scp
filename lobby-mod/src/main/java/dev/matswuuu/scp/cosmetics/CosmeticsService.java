package dev.matswuuu.scp.cosmetics;

import com.google.gson.JsonDeserializer;
import dev.matswuuu.scp.cosmetics.configuration.*;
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
        val typeMap = new HashMap<String, Class<? extends CosmeticsProperties>>();
        typeMap.put("aura", AuraProperties.class);
        typeMap.put("particle", ParticleProperties.class);
        typeMap.put("sound", SoundProperties.class);
        typeMap.put("tag", TagProperties.class);

        JsonUtils.customize(gsonBuilder -> {
            gsonBuilder.registerTypeAdapter(CosmeticsProperties.class, (JsonDeserializer<CosmeticsProperties>) (json, typeOfT, context) -> {
                val obj = json.getAsJsonObject();
                val type = obj.get("type").getAsString().toLowerCase();
                return context.deserialize(json, typeMap.get(type));
            });
        });
    }
}
