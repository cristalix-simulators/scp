package dev.matswuuu.scp.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.payload.RemoveCosmeticsPayload;
import dev.matswuuu.scp.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RemoveCosmeticsPayloadListener implements PayloadListener<RemoveCosmeticsPayload> {

    CosmeticsService cosmeticsService;
    CosmeticsMenu cosmeticsMenu;

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_REMOVE;
    }

    @Override
    public void onMessage(Player player, RemoveCosmeticsPayload payload) {
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        var type = payload.getType();
        cosmeticsService.removeItem(gamePlayer, type);
        cosmeticsMenu.update(gamePlayer);
    }

}
