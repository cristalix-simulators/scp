package dev.matswuuu.scp.cosmetics;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.cosmetics.payload.OpenCosmeticsMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.UpdateCosmeticsMenuPayload;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.util.SCPChannel;

import java.util.Map;

public class CosmeticsMenu {

    private final CosmeticsService cosmeticsService;
    private final MessageService messageService;

    public CosmeticsMenu(CosmeticsService cosmeticsService, MessageService messageService) {
        this.cosmeticsService = cosmeticsService;
        this.messageService = messageService;
    }

    public void open(SCPGamePlayer gamePlayer) {
        update(gamePlayer);
        var categories = cosmeticsService.getCategories().stream()
                .map(CosmeticsCategory::getName)
                .toList();
        var payload = new OpenCosmeticsMenuPayload(cosmeticsService.getCurrencies(), categories);
        messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_MENU_OPEN, payload);
    }

    public void update(SCPGamePlayer gamePlayer) {
        var balanceMap = Map.of("coins", gamePlayer.getCoins());

        var cosmeticsData = gamePlayer.getCosmetics();
        var payload = new UpdateCosmeticsMenuPayload(
                cosmeticsData.getPurchased(),
                cosmeticsData.getSelected(),
                balanceMap
        );
        messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_MENU_UPDATE, payload);
    }

}
