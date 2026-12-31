package dev.matswuuu.scp.donate;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.wada.event.donate.PlayerDonateEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class PlayerDonateEventListener implements Listener {

    private final DonateService donateService;

    public PlayerDonateEventListener(DonateService donateService) {
        this.donateService = donateService;
    }

    @EventHandler
    public void onPlayerDonate(PlayerDonateEvent event) {
        Player player = event.getPlayer();
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        String key = event.getKey();
        int amount = event.getAmount();

        var future = donateService.proceedPurchase(gamePlayer, key, amount)
                .thenApply(invoiceResult -> invoiceResult.isSuccess() ?
                        PlayerDonateEvent.Result.SUCCESS : PlayerDonateEvent.Result.FAIL);
        event.setResult(future);
    }

}
