package dev.matswuuu.scp.donate.processor;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.cosmetics.config.CosmeticsConfig;
import dev.matswuuu.scp.donate.DonateProcessor;
import dev.matswuuu.scp.donate.PurchaseData;
import dev.matswuuu.scp.player.data.SCPGamePlayer;

public class LootBoxDonateProcessor implements DonateProcessor<SCPGamePlayer, Void> {

    private final ConfigSupplier<CosmeticsConfig> cosmeticsConfig;

    public LootBoxDonateProcessor(ConfigSupplier<CosmeticsConfig> cosmeticsConfig) {
        this.cosmeticsConfig = cosmeticsConfig;
    }

    @Override
    public boolean process(SCPGamePlayer gamePlayer, PurchaseData<Void> purchaseData) {
        var lootBoxProperties = cosmeticsConfig.get().getLootBoxes().get(purchaseData.id());
        return lootBoxProperties != null && lootBoxProperties.isDonate();
    }

}
