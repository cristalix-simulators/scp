package dev.matswuuu.scp.cosmetics.lootbox;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.cosmetics.configuration.LootBoxReward;
import dev.matswuuu.scp.cosmetics.payload.lootbox.LoadRewardsPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.OpenCosmeticsLootBoxMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.UnboxLootBoxResponsePayload;
import dev.matswuuu.scp.menu.MenuService;
import dev.matswuuu.scp.player.LobbyPlayerService;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.cosmetics.CosmeticsService;
import dev.matswuuu.scp.cosmetics.config.CosmeticsConfig;
import dev.matswuuu.scp.cosmetics.config.LootBoxProperties;
import dev.matswuuu.scp.util.SCPChannel;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

@Slf4j
public class CosmeticsLootBoxMenu {

    private final MessageService messageService;
    private final CosmeticsService cosmeticsService;
    private final ConfigSupplier<CosmeticsConfig> cosmeticsConfig;
    private final LobbyPlayerService playerService;
    private final MenuService menuService;

    public CosmeticsLootBoxMenu(MessageService messageService,
                                CosmeticsService cosmeticsService,
                                ConfigSupplier<CosmeticsConfig> cosmeticsConfig,
                                LobbyPlayerService playerService,
                                MenuService menuService) {
        this.messageService = messageService;
        this.cosmeticsService = cosmeticsService;
        this.cosmeticsConfig = cosmeticsConfig;
        this.playerService = playerService;
        this.menuService = menuService;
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
        return rewards.subList(loadedCount, Math.min(loadedCount + 40, rewards.size()));
    }

    private CompletableFuture<Integer> getBalance(SCPGamePlayer gamePlayer,
                                                  LootBoxProperties lootBoxProperties) {
        return CompletableFuture.completedFuture(gamePlayer.getCoins());
    }

    public void open(SCPGamePlayer gamePlayer,
                     String id,
                     LootBoxProperties lootBoxProperties) {
        var priceMap = lootBoxProperties.getPriceMap();
        var rewards = getRewards(lootBoxProperties, 0);
        var rewardsCount = lootBoxProperties.getRewards().size();

        getBalance(gamePlayer, lootBoxProperties).thenAccept(balance -> {
            var payload = new OpenCosmeticsLootBoxMenuPayload(
                    id, rewardsCount, rewards, priceMap, balance, 0);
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
            var price = lootBoxProperties.getPriceMap().get(amount).intValue();
            if (price > balance) {
                menuService.showError(gamePlayer, "Недостаточно средств");
                return CompletableFuture.completedFuture(
                        new UnboxLootBoxResponsePayload((List<LootBoxReward>) null));
            }

            gamePlayer.setCoins(gamePlayer.getCoins() - price);
            playerService.updateHud(gamePlayer);
            return CompletableFuture.completedFuture(new UnboxLootBoxResponsePayload(rewards));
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
