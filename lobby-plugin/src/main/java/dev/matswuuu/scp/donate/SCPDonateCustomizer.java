package dev.matswuuu.scp.donate;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.wada.menu.donate.DonateObjectCustomizer;
import dev.matswuuu.wada.menu.donate.data.DonateObject;
import dev.matswuuu.wada.menu.donate.data.TagData;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import org.bukkit.entity.Player;

public class SCPDonateCustomizer implements DonateObjectCustomizer {

    private final DonateService donateService;

    public SCPDonateCustomizer(DonateService donateService) {
        this.donateService = donateService;
    }

    private boolean customizeDiscount(SCPGamePlayer gamePlayer, DonateObject donateObject) {
        double discount = donateService.getDiscount(gamePlayer.getId());
        if (discount == 0) return false;

        TagData discountTag = new TagData()
                .setEmoji("-" + (int) (discount * 100) + "%")
                .setText("\uE109 Скидка")
                .setTooltip("Скидка");

        if (donateObject instanceof DonateItemData donateItemData) {
            donateItemData.setDiscount(discount);
            donateItemData.getTags().add(discountTag);
            return true;
        }

        return false;
    }

    @Override
    public boolean customize(Player player, DonateObject donateObject) {
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        boolean customized = false;

        if (customizeDiscount(gamePlayer, donateObject)) {
            customized = true;
        }

        return customized;
    }

}
