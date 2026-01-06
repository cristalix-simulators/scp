package dev.matswuuu.scp.lobby.cosmetics.lootbox;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.cosmetics.configuration.LootBoxReward;
import dev.matswuuu.scp.cosmetics.payload.lootbox.LoadRewardsPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.OpenCosmeticsLootBoxMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.UnboxLootBoxResponsePayload;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.plugin.cosmetics.CosmeticsService;
import dev.matswuuu.scp.plugin.cosmetics.configuration.CosmeticsConfiguration;
import dev.matswuuu.scp.plugin.cosmetics.configuration.LootBoxProperties;
import dev.matswuuu.scp.plugin.util.ProbabilityMap;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CosmeticsLootBoxMenu {

    MessageService messageService;
    CosmeticsService cosmeticsService;
    DonateService donateService;
    IInvoiceService invoiceService;
    CosmeticsConfiguration cosmeticsConfiguration;

    @PostConstruct
    public void init() {
        for (var lootBoxProperties : cosmeticsConfiguration.getLootBoxes().values()) {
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
            messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_LOOT_BOX_OPEN,
                    payload, JsonMessageSerializer.class);
        });
    }

    public void loadRewards(SCPGamePlayer gamePlayer,
                            LootBoxProperties lootBoxProperties,
                            int loadedCount) {
        var sendRewards = getRewards(lootBoxProperties, loadedCount);
        var payload = new LoadRewardsPayload(sendRewards);
        messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_LOOT_BOX_LOAD,
                payload, JsonMessageSerializer.class);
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
                messageService.send(gamePlayer.getPlayer(), SCPChannel.COSMETICS_LOOT_BOX_UNBOX_RESPONSE,
                        payload, JsonMessageSerializer.class);
            })
        ).exceptionally(e -> {
            log.error("Unexpected error occurred while proceeding opening loot box", e);
            return null;
        });
    }

}
