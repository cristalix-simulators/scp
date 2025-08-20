package dev.matswuuu.scp.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.payload.LoadCosmeticsCategoryPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

import java.util.Map;

@Component
public class LoadCosmeticsCategoryPayloadListener
        implements PayloadListener<LoadCosmeticsCategoryPayload> {

    @Override
    public Class<LoadCosmeticsCategoryPayload> getObjectType() {
        return LoadCosmeticsCategoryPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_CATEGORY_LOAD;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onMessageReceived(LoadCosmeticsCategoryPayload payload) {
        val cosmeticsMenu = CosmeticsMenu.get();
        val category = payload.getCategory();
        val propertyMap = payload.getPropertiesMap();
        cosmeticsMenu.loadCategory(category, (Map<String, CosmeticsProperties>) propertyMap);
    }

}
