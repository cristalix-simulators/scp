package dev.matswuuu.sprukkit.core.donate;

import dev.matswuuu.sprukkit.core.DiscountFunction;
import dev.matswuuu.sprukkit.core.donate.configuration.DonateConfiguration;
import dev.matswuuu.sprukkit.core.donate.configuration.DonateItemProperties;
import dev.matswuuu.sprukkit.core.donate.event.PlayerFailedDonateEvent;
import dev.matswuuu.sprukkit.core.donate.event.PlayerSucceedDonateEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.InvoiceResult;

import java.lang.reflect.InvocationTargetException;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DonateServiceImpl implements DonateService {

    private static final InvoiceResult BYPASS_RESULT;

    static {
        var constructor = InvoiceResult.class.getDeclaredConstructors()[0];
        constructor.setAccessible(true);
        try {
            BYPASS_RESULT = (InvoiceResult) constructor.newInstance(null, null, null);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    IInvoiceService invoiceService;
    DonateConfiguration donateConfiguration;
    @Qualifier("discountFunction")
    DiscountFunction discountFunction;

    @Override
    public DonateItemProperties getDonateItem(String itemKey) {
        var donateItem = donateConfiguration.getItems().get(itemKey);
        Objects.requireNonNull(donateItem, "Donate item with key %s not found".formatted(itemKey));
        return donateItem;
    }

    @Override
    public double getDiscount(UUID playerId) {
        return 0;
    }

    @Override
    public int getDiscountPrice(UUID playerId, String itemKey, int amount) {
        var donateItem = getDonateItem(itemKey);
        var originalPrice = donateItem.getPrice(amount);
        return discountFunction.apply(playerId, itemKey, originalPrice);
    }

    @Override
    public Invoice bill(UUID playerId, String itemKey, int amount) {
        var donateItem = getDonateItem(itemKey);
        var price = getDiscountPrice(playerId, itemKey, amount);

        return Invoice.builder()
                .price(price)
                .category(donateItem.getCategory())
                .allowBonuses(donateItem.isAllowBonuses())
                .description(donateItem.getInvoiceDescription())
                .humanDescription(donateItem.getHumanDescription())
                .build();
    }

    @Override
    public CompletableFuture<InvoiceResult> buy(UUID playerId, String itemKey, int amount) {
        return invoiceService.bill(playerId, bill(playerId, itemKey, amount)).thenApply(invoiceResult -> {
            var player = Bukkit.getPlayer(playerId);
            var itemProperties = getDonateItem(itemKey);

            if (invoiceResult.isSuccess()) {
                new PlayerSucceedDonateEvent(player, itemProperties, itemKey, amount).callEvent();
            } else {
                var error = invoiceResult.getErrorMessage();
                log.info("Invoice error message: {}", error);
                new PlayerFailedDonateEvent(player, itemProperties, itemKey, amount, error).callEvent();
            }

            return invoiceResult;
        }).exceptionally(e -> {
            log.error("Transaction error", e);
            return null;
        });
    }

    @Override
    public CompletableFuture<InvoiceResult> buy(Player player, String itemKey, int amount) {
        if (player.hasPermission(DonateService.BYPASS_PERMISSION)) {
            log.info("Bypassing donate for {}, item: {}, amount: {}", player.getUniqueId(), itemKey, amount);
            var itemProperties = getDonateItem(itemKey);
            new PlayerSucceedDonateEvent(player, itemProperties, itemKey, amount).callEvent();
            // InvoiceResult has package-private constructor
            return CompletableFuture.completedFuture(BYPASS_RESULT);
        } else {
            return buy(player.getUniqueId(), itemKey, amount);
        }
    }

}
