package dev.matswuuu.scp.donate;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.config.donate.DonateConfig;
import dev.matswuuu.scp.config.donate.DonateProductProperties;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import ru.cristalix.core.coupons.ICouponsService;
import ru.cristalix.core.invoice.BalanceData;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.InvoiceResult;
import ru.cristalix.core.invoice.TransactionResult;

import java.lang.reflect.InvocationTargetException;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@Slf4j
public class DonateService {

    public static final String DONATE_KEY = "donate";
    private static final InvoiceResult BYPASS_RESULT;

    private final Set<DonateProcessor<?, ?>> donateProcessors = new HashSet<>();
    private final Set<DonateProductProperties> runtimeProducts = new HashSet<>();

    private final IInvoiceService invoiceService;
    private final ICouponsService couponsService;
    private final ConfigSupplier<DonateConfig> donateConfig;

    static {
        try {
            var transactionResultConstructor = TransactionResult.class
                    .getDeclaredConstructor(int.class, int.class, int.class, int.class, int.class, int.class);
            transactionResultConstructor.setAccessible(true);
            TransactionResult transactionResult = transactionResultConstructor.newInstance(0, 0, 0, 0, 0, 0);

            var invoiceResultConstructor = InvoiceResult.class
                    .getDeclaredConstructor(String.class, BalanceData.class, TransactionResult.class);
            invoiceResultConstructor.setAccessible(true);
            BYPASS_RESULT = invoiceResultConstructor.newInstance(null, new BalanceData(0, 0), transactionResult);
        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public DonateService(IInvoiceService invoiceService,
                         ICouponsService couponsService,
                         ConfigSupplier<DonateConfig> donateConfig) {
        this.invoiceService = invoiceService;
        this.couponsService = couponsService;
        this.donateConfig = donateConfig;
    }

    public void registerProcessor(DonateProcessor<?, ?> processor) {
        donateProcessors.add(processor);
    }

    public Optional<DonateProductProperties> getProduct(String id) {
        return Stream.concat(donateConfig.get().getProducts().stream(), runtimeProducts.stream())
                .filter(product -> product.getId().equals(id))
                .findFirst();
    }

    public boolean isDonate(String id) {
        return getProduct(id).isPresent();
    }

    public DonateProductProperties requireProduct(String id) {
        return getProduct(id).orElseThrow(() -> new IllegalStateException("Product not found: %s".formatted(id)));
    }

    public void registerProduct(DonateProductProperties donateProduct) {
        getProduct(donateProduct.getId()).ifPresent(_ -> {
            throw new IllegalStateException("Duplicate donate product: %s".formatted(donateProduct.getId()));
        });
        runtimeProducts.add(donateProduct);
        log.info("Registered runtime-generated donate product: {}", donateProduct);
    }

    public void unregisterProduct(String id) {
        getProduct(id).ifPresent(runtimeProducts::remove);
    }

    private Invoice createInvoice(SCPGamePlayer gamePlayer, String id, int count) {
        DonateProductProperties product = requireProduct(id);
        int price = getPrice(gamePlayer, id, count);
        return Invoice.builder()
                .price(price)
                .category(product.getCategory())
                .allowBonuses(product.isAllowBonuses())
                .description(product.getDescription(count))
                .humanDescription(product.getHumanDescription(count))
                .build();
    }

    public double getDiscount(UUID playerId) {
        double discount = couponsService.getDiscount(playerId) / 100D;
        return Math.clamp(discount + donateConfig.get().getGlobalDiscount(), 0, 1);
    }

    public int getOriginalPrice(String id, int count) {
        return requireProduct(id).getPrice(count);
    }

    public int getPrice(SCPGamePlayer gamePlayer, String id, int count) {
        int price = getOriginalPrice(id, count);
        return getPrice(gamePlayer, price);
    }

    public int getPrice(SCPGamePlayer gamePlayer, int price) {
        double discount = getDiscount(gamePlayer.getId());
        return price - (int) (price * discount);
    }

    public CompletableFuture<BalanceData> getBalance(SCPGamePlayer gamePlayer) {
        return invoiceService.getBalanceData(gamePlayer.getId())
                .thenApply(balanceData -> {
                    BalanceData copy = new BalanceData(balanceData.getBalanceId(), balanceData.getTotalCrystals());
                    copy.setCrystals(balanceData.getCrystals());
                    copy.setCoins(balanceData.getCoins());
                    copy.setVisualCoins(balanceData.getVisualCoins());
                    return copy;
                });
    }

    public CompletableFuture<InvoiceResult> proceedPurchase(SCPGamePlayer gamePlayer,
                                                            String id,
                                                            int count) {
        return proceedPurchase(gamePlayer, id, count, null);
    }

    public CompletableFuture<InvoiceResult> proceedPurchase(SCPGamePlayer gamePlayer,
                                                            String id,
                                                            int count,
                                                            Object data) {
        Invoice invoice = createInvoice(gamePlayer, id, count);
        PurchaseData<?> purchaseData = new PurchaseData<>(id, count, invoice, data);
        return proceedPurchase(gamePlayer, purchaseData);
    }

    public CompletableFuture<InvoiceResult> proceedPurchase(SCPGamePlayer gamePlayer,
                                                            PurchaseData<?> purchaseData) {
        UUID playerId = gamePlayer.getId();

        Player player = gamePlayer.getPlayer();
        if (player.hasPermission("scp.donate.free-donate")) {
            log.warn("Free donate grant via 'scp.donate.free-donate'. PlayerId={}, purchaseData={}", playerId, purchaseData);
            processPurchase(gamePlayer, purchaseData);
            return CompletableFuture.completedFuture(BYPASS_RESULT);
        }

        return invoiceService.bill(playerId, purchaseData.invoice())
                .whenComplete((result, e) -> {
                    if (e != null) {
                        log.error("Failed to proceed donate purchase. PlayerId={}, purchaseData={}", playerId, purchaseData, e);
                        return;
                    }

                    if (result.isSuccess()) {
                        processPurchase(gamePlayer, purchaseData);
                    } else {
                        log.warn("Donate purchase declined. playerId={}, purchaseData={}, result={}", playerId, purchaseData, result);
                    }
                });
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void processPurchase(SCPGamePlayer gamePlayer, PurchaseData purchaseData) {
        log.info("Processing purchase. playerId={}, purchaseData={}", gamePlayer.getId(), purchaseData);

        for (DonateProcessor processor : donateProcessors) {
            if (processor.process(gamePlayer, purchaseData)) {
                gamePlayer.getPurchasedDonate().merge(purchaseData.id(), purchaseData.count(), Integer::sum);
                log.info("Succeed purchase. playerId={}, purchaseData={}", gamePlayer.getId(), purchaseData);
                return;
            }
        }

        throw new IllegalStateException("Failed to proceed donate purchase for %s".formatted(purchaseData));
    }

}
