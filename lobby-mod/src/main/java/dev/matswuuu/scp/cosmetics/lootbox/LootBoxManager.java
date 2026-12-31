package dev.matswuuu.scp.cosmetics.lootbox;

import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.cosmetics.payload.lootbox.LoadRewardsPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.OpenCosmeticsLootBoxMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.lootbox.UnboxLootBoxResponsePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.LootBoxData;
import dev.matswuuu.simulator.LootBoxReward;
import dev.matswuuu.simulator.LootBoxSettings;
import dev.matswuuu.simulator.RollSpeed;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.checkerframework.framework.qual.Covariant;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class LootBoxManager implements Bean {

    private CosmeticsLootBoxMenu lootBoxMenu;

    @Override
    public void init() {
        MessageService.registerListener(OpenCosmeticsLootBoxMenuPayload.class, SCPChannel.COSMETICS_LOOT_BOX_OPEN, this::openMenu);
        MessageService.registerListener(LoadRewardsPayload.class, SCPChannel.COSMETICS_LOOT_BOX_LOAD, this::loadRewards);
        MessageService.registerListener(UnboxLootBoxResponsePayload.class, SCPChannel.COSMETICS_LOOT_BOX_UNBOX_RESPONSE, this::unbox);
    }

    private void openMenu(OpenCosmeticsLootBoxMenuPayload payload) {
        val amounts = new HashSet<>(Arrays.asList(1, 3, 5));
        val speeds = new HashSet<>(Arrays.asList(RollSpeed.DEFAULT, RollSpeed.FAST));
        val rarityColors = new TreeMap<Double, Color>();
        rarityColors.put(0.6, null);
        rarityColors.put(0.4, Palette.GREEN_LIGHT);
        rarityColors.put(0.25, Palette.BLUE);
        rarityColors.put(0.1, Palette.PURPLE_LIGHT);
        rarityColors.put(0.0, Palette.YELLOW_LIGHT);

        val settings = new LootBoxSettings()
                .setTitle("Лутбокс с косметикой")
                .setRollSpeeds(speeds)
                .setAmounts(amounts)
                .setCurrencyEmoji("\uE03C")
                .setRarityColorProvider((Function<RewardElement, Color>) lootBoxReward ->
                        rarityColors.floorEntry(lootBoxReward.getProbability()).getValue());

        val rewards = payload.getRewards().stream()
                .map(reward -> (LootBoxReward) new RewardElement(
                        reward.getId(), reward.getProbability(), reward.getItemProperties()))
                .collect(Collectors.toSet());
        val data = new LootBoxData()
                .setAvailableAmounts(amounts)
                .setAvailableSpeeds(speeds)
                .setPriceMap(payload.getPriceMap())
                .setBalance(payload.getBalance())
                .setDiscount(payload.getDiscount())
                .setRewards(rewards)
                .setRewardsCount(payload.getRewardsCount());

        this.lootBoxMenu = new CosmeticsLootBoxMenu(settings, data, payload.getId());
        lootBoxMenu.open();
    }

    private void loadRewards(LoadRewardsPayload payload) {
        lootBoxMenu.loadRewards(payload);
    }

    private void unbox(UnboxLootBoxResponsePayload payload) {
        lootBoxMenu.getData().setBalance(payload.getBalance());

        val errorMessage = payload.getErrorMessage();
        if (errorMessage == null && payload.getRewards() == null) {
            lootBoxMenu.stopUnboxing();
            return;
        }

        if (errorMessage == null) {
            val rewards = payload.getRewards().stream()
                    .map(reward -> (LootBoxReward) new RewardElement(
                            reward.getId(), reward.getProbability(), reward.getItemProperties()))
                    .collect(Collectors.toList());
            lootBoxMenu.roll(rewards);
        } else {
            lootBoxMenu.error(errorMessage);
        }
    }

}