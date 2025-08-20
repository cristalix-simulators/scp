package dev.matswuuu.scp.lobby.cosmetics.listener;

import dev.matswuuu.scp.plugin.cosmetics.CosmeticsService;
import dev.matswuuu.scp.lobby.cosmetics.payload.JsonLoadCosmeticsCategoryPayload;
import dev.matswuuu.scp.lobby.cosmetics.payload.LoadCosmeticsCategoryRequestPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Objects;

@Component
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

        var sendPayload = new JsonLoadCosmeticsCategoryPayload(category, propertiesMap);
        messageService.send(player, SCPChannel.COSMETICS_CATEGORY_LOAD, sendPayload);
    }

}
