package dev.matswuuu.scp.cosmetics.lootbox;

import dev.matswuuu.scp.Reward;
import dev.matswuuu.scp.cosmetics.payload.lootbox.OpenCosmeticsLootBoxMenuPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.simulators.*;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LootBoxManager implements Manager {

    CompletableFuture<Set<Reward>> rewardsFuture;

    @Override
    public void initialize() {
        MessageService.registerListener(
                OpenCosmeticsLootBoxMenuPayload.class, SCPChannel.COSMETICS_LOOT_BOX_OPEN,
                this::openMenu
        );
    }

    private void openMenu(OpenCosmeticsLootBoxMenuPayload payload) {
        val amounts = CollectionUtils.setOf(1, 3, 5);
        val speeds = CollectionUtils.setOf(RollSpeed.DEFAULT, RollSpeed.FAST);
        val rarityColors = new TreeMap<Double, Color>();
        rarityColors.put(0.6, null);
        rarityColors.put(0.4, Palette.GREEN_LIGHT);
        rarityColors.put(0.25, Palette.BLUE);
        rarityColors.put(0.1, Palette.PURPLE_LIGHT);
        rarityColors.put(0.0, Palette.YELLOW_LIGHT);

        val settings = new LootBoxSettings()
                .setRollSpeeds(speeds)
                .setAmounts(amounts)
                .setCurrencyEmoji("\uE03D")
                .setRarityColorProvider((Function<Reward, Color>) lootBoxReward ->
                        rarityColors.floorEntry(lootBoxReward.getProbability()).getValue());

        val rewards = new ArrayList<LootBoxReward>();
        for (int i = 0; i < 100; i++) {
            rewards.add(new Reward(String.format("reward-%s", i), 0.01 * i));
        }
        LootBoxData data = new LootBoxData()
                .setAvailableAmounts(amounts)
                .setAvailableSpeeds(speeds)
                .setPriceMap(payload.getPriceMap())
                .setDiscount(payload.getDiscount())
                .setRewards(new HashSet<>(rewards))
                .setRewardsCount(rewards.size());

        new LootBoxMenu(settings, data){
            @Override
            public CompletableFuture<Collection<LootBoxReward>> loadRewards(int loadedCount) {
                val future = new CompletableFuture<Collection<LootBoxReward>>();
                Enginex.getTimerManager().after(1, task -> {
                    val loaded = rewards.subList(loadedCount, Math.min(loadedCount + 10, rewards.size() - 1));
                    future.complete(loaded);
                });
                return future;
            }
        }.open();
    }

    private void loadRewards() {
        if (rewardsFuture == null) return;
    }

}
