package dev.matswuuu.scp.cosmetics.lootbox;

import dev.matswuuu.scp.cosmetics.payload.lootbox.LoadRewardsPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.RequestLoadRewardsPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.UnboxLootBoxPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.simulators.LootBoxData;
import dev.matswuuu.simulators.LootBoxMenu;
import dev.matswuuu.simulators.LootBoxReward;
import dev.matswuuu.simulators.LootBoxSettings;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import lombok.val;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class CosmeticsLootBoxMenu extends LootBoxMenu {

    private final String lootBoxId;
    private CompletableFuture<Collection<? extends LootBoxReward>> rewardsFuture;

    public CosmeticsLootBoxMenu(LootBoxSettings settings,
                                LootBoxData data,
                                String lootBoxId) {
        super(settings, data);
        this.lootBoxId = lootBoxId;
    }

    @Override
    protected void sendRoll(int amount) {
        val payload = new UnboxLootBoxPayload(lootBoxId, amount);
        MessageService.get().sendJson(SCPChannel.COSMETICS_LOOT_BOX_UNBOX, payload);
    }

    @Override
    public CompletableFuture<Collection<? extends LootBoxReward>> loadRewards(int loadedCount) {
        rewardsFuture = new CompletableFuture<>();
        val payload = new RequestLoadRewardsPayload(lootBoxId, loadedCount);
        MessageService.get().sendJson(SCPChannel.COSMETICS_LOOT_BOX_REQUEST_LOAD, payload);
        return rewardsFuture;
    }

    public void loadRewards(LoadRewardsPayload payload) {
        if (rewardsFuture == null) return;

        val rewards = payload.getRewards().stream()
                .map(reward -> new RewardElement(reward.getId(), reward.getProbability(), reward.getItemProperties()))
                .collect(Collectors.toSet());
        rewardsFuture.complete(rewards);
    }

}
