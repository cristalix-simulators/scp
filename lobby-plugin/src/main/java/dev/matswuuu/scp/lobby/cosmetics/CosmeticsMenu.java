package dev.matswuuu.scp.lobby.cosmetics;

import dev.matswuuu.scp.cosmetics.CosmeticsCategory;
import dev.matswuuu.scp.cosmetics.payload.OpenCosmeticsMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.UpdateCosmeticsMenuPayload;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.plugin.cosmetics.CosmeticsService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CosmeticsMenu {

    CosmeticsService cosmeticsService;
    IInvoiceService invoiceService;
    MessageService messageService;

    public void open(SCPGamePlayer gamePlayer) {
        update(gamePlayer).thenAccept(_ -> {
            var categories = cosmeticsService.getCategories().stream()
                    .map(CosmeticsCategory::getName)
                    .toList();
            var payload = new OpenCosmeticsMenuPayload(cosmeticsService.getCurrencies(), categories);
            messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_MENU_OPEN,
                    payload, JsonMessageSerializer.class);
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
            messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_MENU_UPDATE,
                    payload, JsonMessageSerializer.class);
        }).exceptionally(e -> {
            log.error("Error updating cosmetics menu for player {}", gamePlayer.getId(), e);
            return null;
        });
    }

}
