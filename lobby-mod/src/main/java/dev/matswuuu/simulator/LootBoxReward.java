package dev.matswuuu.simulator;

import gg.cristalix.enginex.element.AbstractElement;

public interface LootBoxReward {

    String getId();

    double getProbability();

    AbstractElement<?> getDisplayElement();

    // TODO: Maybe add methods like formatSlotElement, formatPreviewElement

    default boolean isDropped() {
        return true;
    }

    default boolean isBanned() {
        return false;
    }

}
