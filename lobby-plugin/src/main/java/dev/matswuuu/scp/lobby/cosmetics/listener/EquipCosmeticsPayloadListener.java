package dev.matswuuu.scp.lobby.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.payload.EquipCosmeticsPayload;
import dev.matswuuu.scp.lobby.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.plugin.cosmetics.CosmeticsService;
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
public class EquipCosmeticsPayloadListener implements PayloadListener<EquipCosmeticsPayload> {

    CosmeticsService cosmeticsService;
    CosmeticsMenu cosmeticsMenu;

    @Override
    public Class<? extends MessageDeserializer> getDeserializerClass() {
        return JsonMessageDeserializer.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_EQUIP;
    }

    @Override
    public void onMessage(Player player, EquipCosmeticsPayload payload) {
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(player);
        var itemName = payload.getItemName();
        cosmeticsService.equipItem(gamePlayer, itemName);
        cosmeticsMenu.update(gamePlayer);
    }

}
