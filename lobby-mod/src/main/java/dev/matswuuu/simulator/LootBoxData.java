package dev.matswuuu.simulator;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Accessors(chain = true)
@Data
public class LootBoxData {

    // We need modifiable collection here
    private Set<LootBoxReward> rewards = new HashSet<>();
    private int rewardsCount;
    private Set<RollSpeed> availableSpeeds = Collections.emptySet();
    private Set<Integer> availableAmounts = Collections.emptySet();
    // Key - amount, value - price
    private Map<Integer, Double> priceMap = Collections.emptyMap();
    private double balance;
    private double discount;

}
