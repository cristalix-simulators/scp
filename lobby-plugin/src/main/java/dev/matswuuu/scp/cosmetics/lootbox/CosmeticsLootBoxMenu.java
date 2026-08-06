package dev.matswuuu.scp.cosmetics.lootbox;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.cosmetics.configuration.LootBoxReward;
import dev.matswuuu.scp.cosmetics.payload.lootbox.LoadRewardsPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.OpenCosmeticsLootBoxMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.UnboxLootBoxResponsePayload;
import dev.matswuuu.scp.donate.DonateService;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.cosmetics.config.CosmeticsConfig;
import dev.matswuuu.scp.cosmetics.config.LootBoxProperties;
import dev.matswuuu.scp.util.SCPChannel;
import lombok.extern.slf4j.Slf4j;
import ru.cristalix.core.invoice.IInvoiceService;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

@Slf4j
public class CosmeticsLootBoxMenu {

    private final MessageService messageService;
    private final CosmeticsService cosmeticsService;
    private final DonateService donateService;
    private final IInvoiceService invoiceService;
    private final ConfigSupplier<CosmeticsConfig> cosmeticsConfig;

    public CosmeticsLootBoxMenu(MessageService messageService,
                                CosmeticsService cosmeticsService,
                                DonateService donateService,
                                IInvoiceService invoiceService,
                                ConfigSupplier<CosmeticsConfig> cosmeticsConfig) {
        this.messageService = messageService;
        this.cosmeticsService = cosmeticsService;
        this.donateService = donateService;
        this.invoiceService = invoiceService;
        this.cosmeticsConfig = cosmeticsConfig;
    }

    public void init() {
        for (var lootBoxProperties : cosmeticsConfig.get().getLootBoxes().values()) {
            var rewards = lootBoxProperties.getRewards();
            for (var reward : rewards) {
                var id = reward.getId();
                var category = cosmeticsService.getCategoryByItem(id);
                var itemProperties = cosmeticsService.getCosmeticsProperties(category.getType(), reward.getId());
                reward.setItemProperties(itemProperties);
            }
        }
    }

    private List<LootBoxReward> getRewards(LootBoxProperties lootBoxProperties, int loadedCount) {
        var rewards = lootBoxProperties.getRewards();
        return rewards.subList(loadedCount, Math.min(loadedCount + 40, rewards.size() - 1));
    }

    private CompletableFuture<Integer> getBalance(SCPGamePlayer gamePlayer,
                                                  LootBoxProperties lootBoxProperties) {
        if (lootBoxProperties.isDonate()) {
            return invoiceService.getBalanceData(gamePlayer.getId())
                    .thenApply(balanceData -> balanceData.getCrystals() + balanceData.getCoins());
        } else {
            return CompletableFuture.completedFuture(gamePlayer.getCoins());
        }
    }

    public void open(SCPGamePlayer gamePlayer,
                     String id,
                     LootBoxProperties lootBoxProperties) {
        var priceMap = lootBoxProperties.getPriceMap();
        var discount = donateService.getDiscount(gamePlayer.getId());
        var rewards = getRewards(lootBoxProperties, 0);
        var rewardsCount = lootBoxProperties.getRewards().size();

        getBalance(gamePlayer, lootBoxProperties).thenAccept(balance -> {
            var payload = new OpenCosmeticsLootBoxMenuPayload(
                    id, rewardsCount, rewards, priceMap, balance, discount);
            messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_LOOT_BOX_OPEN, payload);
        });
    }

    public void loadRewards(SCPGamePlayer gamePlayer,
                            LootBoxProperties lootBoxProperties,
                            int loadedCount) {
        var sendRewards = getRewards(lootBoxProperties, loadedCount);
        var payload = new LoadRewardsPayload(sendRewards);
        messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_LOOT_BOX_LOAD, payload);
    }

    public void unbox(SCPGamePlayer gamePlayer,
                      LootBoxProperties lootBoxProperties,
                      int amount) {
        var probabilityMap = lootBoxProperties.getProbabilityMap();
        var rewards = IntStream.range(0, amount)
                .mapToObj(_ -> probabilityMap.get())
                .toList();

        getBalance(gamePlayer, lootBoxProperties).thenCompose(balance -> {
            if (gamePlayer.getPlayer().hasPermission("sprukkit.donate.bypass")) {
                return CompletableFuture.completedFuture(new UnboxLootBoxResponsePayload(rewards));
            }

            var discount = donateService.getDiscount(gamePlayer.getId());
            var price = (int) (lootBoxProperties.getPriceMap().get(amount) * (1 - discount));
            if (price > balance) {
                return CompletableFuture.completedFuture(
                        new UnboxLootBoxResponsePayload(SCPi18n.SCP_LOBBY_LOOT_CASE_ERROR_BALANCE));
            }

            if (lootBoxProperties.isDonate()) {
                return CompletableFuture.completedFuture(new UnboxLootBoxResponsePayload(rewards));

                // TODO: Uncomment later
//                return donateService.buy(gamePlayer.getPlayer(), "loot-box", amount).thenApply(invoiceResult -> {
//                    if (invoiceResult == null || invoiceResult.isSuccess()) {
//                        return new UnboxLootBoxResponsePayload(rewards);
//                    } else {
//                        return new UnboxLootBoxResponsePayload(invoiceResult.getErrorMessage());
//                    }
//                });
            } else {
                gamePlayer.setCoins(gamePlayer.getCoins() - price);
                return CompletableFuture.completedFuture(new UnboxLootBoxResponsePayload(rewards));
            }
        }).thenAccept(payload ->
            getBalance(gamePlayer, lootBoxProperties).thenAccept(balance -> {
                if (payload.getRewards() != null) {
                    var purchased = gamePlayer.getCosmetics().getPurchased();
                    for (var reward : payload.getRewards()) {
                        purchased.add(reward.getId());
                    }
                }

                payload.setBalance(balance);
                messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_LOOT_BOX_UNBOX_RESPONSE, payload);
            })
        ).exceptionally(e -> {
            log.error("Unexpected error occurred while proceeding opening loot box", e);
            return null;
        });
    }

}
