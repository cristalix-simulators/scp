package dev.matswuuu.scp.cosmetics;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.cosmetics.payload.OpenCosmeticsMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.UpdateCosmeticsMenuPayload;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.util.SCPChannel;
import lombok.extern.slf4j.Slf4j;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
public class CosmeticsMenu {

    private final CosmeticsService cosmeticsService;
    private final IInvoiceService invoiceService;
    private final MessageService messageService;

    public CosmeticsMenu(CosmeticsService cosmeticsService,
                         IInvoiceService invoiceService,
                         MessageService messageService) {
        this.cosmeticsService = cosmeticsService;
        this.invoiceService = invoiceService;
        this.messageService = messageService;
    }

    public void open(SCPGamePlayer gamePlayer) {
        update(gamePlayer).thenAccept(_ -> {
            var categories = cosmeticsService.getCategories().stream()
                    .map(CosmeticsCategory::getName)
                    .toList();
            var payload = new OpenCosmeticsMenuPayload(cosmeticsService.getCurrencies(), categories);
            messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_MENU_OPEN, payload);
        });
    }

    public CompletableFuture<Void> update(SCPGamePlayer gamePlayer) {
        return invoiceService.getBalanceData(gamePlayer.getId()).thenAccept(balanceData -> {
            var balanceMap = Map.of(
                    "donate", balanceData.getCrystals() + balanceData.getCoins(),
                    "coins", gamePlayer.getCoins()
            );

            var cosmeticsData = gamePlayer.getCosmetics();
            var payload = new UpdateCosmeticsMenuPayload(
                    cosmeticsData.getPurchased(),
                    cosmeticsData.getSelected(),
                    balanceMap
            );
            messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_MENU_UPDATE, payload);
        }).exceptionally(e -> {
            log.error("Error updating cosmetics menu for player {}", gamePlayer.getId(), e);
            return null;
        });
    }

}
