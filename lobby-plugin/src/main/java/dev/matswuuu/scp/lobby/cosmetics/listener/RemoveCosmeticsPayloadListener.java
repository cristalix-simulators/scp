package dev.matswuuu.scp.lobby.cosmetics.listener;

import dev.matswuuu.scp.lobby.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.lobby.cosmetics.payload.JsonBuyCosmeticsPayload;
import dev.matswuuu.scp.lobby.cosmetics.payload.JsonRemoveCosmeticsPayload;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.plugin.cosmetics.CosmeticsService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.PayloadListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RemoveCosmeticsPayloadListener implements PayloadListener<JsonRemoveCosmeticsPayload> {

    CosmeticsService cosmeticsService;
    CosmeticsMenu cosmeticsMenu;

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_REMOVE;
    }

    @Override
    public void onMessage(Player player, JsonRemoveCosmeticsPayload payload) {
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(player);
        var type = payload.getType();
        cosmeticsService.removeItem(gamePlayer, type);
        cosmeticsMenu.update(gamePlayer);
    }

}
