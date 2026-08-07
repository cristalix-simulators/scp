package dev.matswuuu.scp.cosmetics.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.scp.cosmetics.payload.BuyCosmeticsPayload;
import dev.matswuuu.scp.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.donate.DonateService;
import dev.matswuuu.scp.player.LobbyPlayerService;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.util.SCPChannel;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BuyCosmeticsPayloadListener implements PayloadListener<BuyCosmeticsPayload> {

    CosmeticsService cosmeticsService;
    CosmeticsMenu cosmeticsMenu;
    LobbyPlayerService playerService;
    DonateService donateService;

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_BUY;
    }

    @Override
    public void onMessage(Player player, BuyCosmeticsPayload payload) {
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        var itemName = payload.getItemName();
        if (cosmeticsService.getItem(itemName) == null) return;

        // TODO: add donate and coins logic
        gamePlayer.getCosmetics().getPurchased().add(itemName);
        cosmeticsService.equipItem(gamePlayer, itemName);
        cosmeticsMenu.update(gamePlayer);
        // Update coins
        playerService.updateHud(gamePlayer);
//        donateService.buy()
    }

}
