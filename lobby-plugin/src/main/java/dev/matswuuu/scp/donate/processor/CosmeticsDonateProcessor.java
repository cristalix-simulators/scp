package dev.matswuuu.scp.donate.processor;

import dev.matswuuu.scp.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.donate.DonateProcessor;
import dev.matswuuu.scp.donate.PurchaseData;
import dev.matswuuu.scp.player.data.SCPGamePlayer;

public class CosmeticsDonateProcessor implements DonateProcessor<SCPGamePlayer, Void> {

    private final CosmeticsService cosmeticsService;
    private final CosmeticsMenu cosmeticsMenu;

    public CosmeticsDonateProcessor(CosmeticsService cosmeticsService,
                                    CosmeticsMenu cosmeticsMenu) {
        this.cosmeticsService = cosmeticsService;
        this.cosmeticsMenu = cosmeticsMenu;
    }

    @Override
    public boolean process(SCPGamePlayer gamePlayer, PurchaseData<Void> purchaseData) {
        var itemName = purchaseData.id();
        if (cosmeticsService.getItem(itemName) == null) return false;

        gamePlayer.getCosmetics().getPurchased().add(itemName);
        cosmeticsService.equipItem(gamePlayer, itemName);
        cosmeticsMenu.update(gamePlayer);
        return true;
    }

}
