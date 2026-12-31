package dev.matswuuu.scp.cosmetics;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.cosmetics.configuration.*;
import dev.matswuuu.scp.cosmetics.payload.LoadCosmeticsCategoryPayload;
import dev.matswuuu.message.JsonUtils;
import dev.matswuuu.scp.cosmetics.payload.OpenCosmeticsMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.UpdateCosmeticsMenuPayload;
import dev.matswuuu.scp.util.SCPChannel;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

public class CosmeticsService implements Bean {

    @Override
    public void init() {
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

        MessageService.registerListener(
                OpenCosmeticsMenuPayload.class, SCPChannel.COSMETICS_MENU_OPEN,
                payload -> {
                    val cosmeticsMenu = CosmeticsMenu.get();
                    cosmeticsMenu.setCurrencyMap(payload.getCurrencyMap());
                    cosmeticsMenu.open(payload.getCategoryNames());
                }
        );
        MessageService.registerListener(
                UpdateCosmeticsMenuPayload.class, SCPChannel.COSMETICS_MENU_UPDATE,
                payload -> {
                    val cosmeticsMenu = CosmeticsMenu.get();
                    cosmeticsMenu.setBalance(payload.getBalanceMap());
                    cosmeticsMenu.setPurchased(payload.getPurchased());
                    cosmeticsMenu.setSelectedMap(payload.getSelected());
                }
        );
        MessageService.registerListener(
                LoadCosmeticsCategoryPayload.class, SCPChannel.COSMETICS_CATEGORY_LOAD,
                payload -> {
                    val cosmeticsMenu = CosmeticsMenu.get();
                    val category = payload.getCategory();
                    val propertyMap = payload.getPropertiesMap();
                    cosmeticsMenu.loadCategory(category, (Map<String, CosmeticsProperties>) propertyMap);
                }
        );
    }

}