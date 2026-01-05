package dev.matswuuu.scp.lobby.cosmetics;

import dev.matswuuu.scp.cosmetics.payload.OpenCosmeticsMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.OpenCosmeticsLootBoxMenuPayload;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CosmeticsLootBoxMenu {

    MessageService messageService;

    public void open(SCPGamePlayer gamePlayer) {
        var payload = new OpenCosmeticsLootBoxMenuPayload("asd");
        messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_LOOT_BOX_OPEN,
                payload, JsonMessageSerializer.class);
    }

}
