package dev.matswuuu.scp.donate;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.Currency;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public class SCPBalanceProvider implements Function<UUID, CompletableFuture<BalanceData>> {

    private final IInvoiceService invoiceService;

    public SCPBalanceProvider(IInvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @Override
    public CompletableFuture<BalanceData> apply(UUID playerId) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            return CompletableFuture.completedFuture(new BalanceData());
        }

        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        BalanceData balanceData = new BalanceData()
                .setPurchasedItems(gamePlayer.getPurchasedDonate().keySet());

        return invoiceService.getBalanceData(playerId)
                .thenApply(balance -> {
                    balanceData.setBalance(Currency.CRYSTALS.getKey(), balance.getCrystals());
                    balanceData.setBalance(Currency.COINS.getKey(), balance.getCoins());
                    return balanceData;
                });
    }

}
