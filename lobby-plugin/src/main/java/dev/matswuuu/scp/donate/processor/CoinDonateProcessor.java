package dev.matswuuu.scp.donate.processor;

import dev.matswuuu.scp.donate.DonateProcessor;
import dev.matswuuu.scp.donate.PurchaseData;
import dev.matswuuu.scp.player.LobbyPlayerService;
import dev.matswuuu.scp.player.data.SCPGamePlayer;

public class CoinDonateProcessor implements DonateProcessor<SCPGamePlayer, Void> {

    private static final String COIN_ID = "coin";

    private final LobbyPlayerService playerService;

    public CoinDonateProcessor(LobbyPlayerService playerService) {
        this.playerService = playerService;
    }

    @Override
    public boolean process(SCPGamePlayer gamePlayer, PurchaseData<Void> purchaseData) {
        if (!COIN_ID.equals(purchaseData.id())) return false;

        playerService.addCoins(gamePlayer, purchaseData.count());
        return true;
    }

}
