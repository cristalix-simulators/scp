package dev.matswuuu.sprukkit.core.donate;

import dev.matswuuu.sprukkit.core.donate.configuration.DonateItemProperties;
import org.bukkit.entity.Player;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.InvoiceResult;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface DonateService {

    String BYPASS_PERMISSION = "sprukkit.donate.bypass";

    DonateItemProperties getDonateItem(String itemKey);

    double getDiscount(UUID playerId);

    int getDiscountPrice(UUID playerId, String itemKey, int amount);

    Invoice bill(UUID playerId, String itemKey, int amount);

    CompletableFuture<InvoiceResult> buy(UUID playerId, String itemKey, int amount);

    CompletableFuture<InvoiceResult> buy(Player player, String itemKey, int amount);

}
