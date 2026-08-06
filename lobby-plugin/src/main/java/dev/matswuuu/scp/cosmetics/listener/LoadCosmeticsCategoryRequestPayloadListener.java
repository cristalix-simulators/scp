package dev.matswuuu.scp.cosmetics.listener;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.cosmetics.payload.LoadCosmeticsCategoryPayload;
import dev.matswuuu.scp.cosmetics.payload.LoadCosmeticsCategoryRequestPayload;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

import java.util.Objects;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LoadCosmeticsCategoryRequestPayloadListener
        implements PayloadListener<LoadCosmeticsCategoryRequestPayload> {

    CosmeticsService cosmeticsService;
    MessageService messageService;

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_CATEGORY_LOAD_REQUEST;
    }

    @Override
    public void onMessage(Player player, LoadCosmeticsCategoryRequestPayload payload) {
        var category = cosmeticsService.getCategory(payload.getCategoryName());
        Objects.requireNonNull(category);
        var propertiesMap = cosmeticsService.getCosmeticsProperties(category.getType());
        Objects.requireNonNull(propertiesMap);

        var sendPayload = new LoadCosmeticsCategoryPayload(category, propertiesMap);
        messageService.send(player, SCPChannel.COSMETICS_CATEGORY_LOAD, sendPayload);
    }

}
