package dev.matswuuu.scp.cosmetics.lootbox.listener;

import dev.matswuuu.scp.Reward;
import dev.matswuuu.scp.cosmetics.payload.lootbox.OpenCosmeticsLootBoxMenuPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.simulators.*;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import lombok.val;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

@Component
public class OpenCosmeticsLootBoxMenuPayloadListener
        implements PayloadListener<OpenCosmeticsLootBoxMenuPayload> {

    @Override
    public Class<OpenCosmeticsLootBoxMenuPayload> getObjectType() {
        return OpenCosmeticsLootBoxMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_LOOT_BOX_OPEN;
    }

    @Override
    public void onMessageReceived(OpenCosmeticsLootBoxMenuPayload payload) {
        LootBoxSettings settings = new LootBoxSettings()
                .setEnableDropHide(true)
                .setEnableBan(true)
                .setRollSpeeds(CollectionUtils.setOf(RollSpeed.DEFAULT, RollSpeed.FAST, RollSpeed.AUTO))
                .setAmounts(CollectionUtils.setOf(1, 3, 5))
                .setMaxRolls(5)
                .setCurrencyEmoji("A")
                .setRarityColorProvider((Function<Reward, Color>) lootBoxReward -> null);

        val rewards = new ArrayList<LootBoxReward>();
        for (int i = 0; i < 100; i++) {
            rewards.add(new Reward(String.format("reward-%s", i), 0.01 * i));
        }
        LootBoxData data = new LootBoxData()
                .setAvailableAmounts(CollectionUtils.setOf(1, 3))
                .setAvailableSpeeds(CollectionUtils.setOf(RollSpeed.DEFAULT, RollSpeed.AUTO))
                .setPriceMap(new HashMap<Integer, Double>() {{
                    put(1, 100D);
                    put(3, 250D);
                    put(5, 400D);
                }})
                .setDiscount(0.3)
                .setRewards(new HashSet<>(rewards.subList(0, 5)))
                .setRewardsCount(rewards.size());

        new LootBoxMenu(settings, data){
            @Override
            public CompletableFuture<Collection<LootBoxReward>> loadRewards(int loadedCount) {
                val future = new CompletableFuture<Collection<LootBoxReward>>();

                val loaded = rewards.subList(loadedCount, Math.min(loadedCount + 10, rewards.size() - 1));

                Enginex.getTimerManager().after(3, task -> future.complete(loaded));

                return future;
            }
        }.open();
    }

}
