package dev.matswuuu.simulator;

import dev.matswuuu.simulator.element.ConfirmationModal;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface LootBox {

    LootBoxSettings getSettings();

    LootBoxData getData();

    ConfirmationModal getConfirmationModal();

    default void confirm(String text, Runnable onConfirm) {
        getConfirmationModal().open(text, onConfirm);
    }

    RollSpeed getSelectedSpeed();

    void setSelectedSpeed(RollSpeed selectedSpeed);

    int getSelectedAmount();

    void setSelectedAmount(int amount);

    default double getRawPrice(int amount) {
        LootBoxData data = getData();
        Map<Integer, Double> priceMap = data.getPriceMap();
        return priceMap.get(1) * amount;
    }

    default double getPrice(int amount) {
        LootBoxData data = getData();
        Map<Integer, Double> priceMap = data.getPriceMap();
        double discount = data.getDiscount();
        return priceMap.get(amount) * (1 - discount);
    }

    default CompletableFuture<Collection<? extends LootBoxReward>> loadRewards(int loadedCount) {
        return CompletableFuture.completedFuture(getData().getRewards());
    }

    void unbox();

    void stopUnboxing();

}
