package dev.matswuuu.scp.lobby.cosmetics.lootbox;

import dev.matswuuu.scp.cosmetics.payload.lootbox.UnboxLootBoxPayload;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.json.JsonMessageDeserializer;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UnboxLootBoxPayloadListener implements PayloadListener<UnboxLootBoxPayload> {

    LootBoxService lootBoxService;
    CosmeticsLootBoxMenu lootBoxMenu;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_LOOT_BOX_UNBOX;
    }

    @Override
    public void onMessage(Player player, UnboxLootBoxPayload payload) {
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(player);
        var lootBoxId = payload.getLootBoxId();
        var amount = payload.getAmount();
        var lootBoxProperties = lootBoxService.getLootBoxProperties(lootBoxId);
        lootBoxMenu.unbox(gamePlayer, lootBoxProperties, amount);
    }

}
