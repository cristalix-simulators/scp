package dev.matswuuu.sprukkit.core;

import java.util.UUID;

@FunctionalInterface
public interface DiscountFunction {

    int apply(UUID playerId, String itemKey, int originalPrice);

}
