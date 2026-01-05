package dev.matswuuu.scp.cosmetics.payload.lootbox;

import dev.matswuuu.scp.cosmetics.configuration.LootBoxReward;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class LoadRewardsPayload {

    Set<LootBoxReward> rewards;
    Map<Integer, Double> priceMap;
    double discount;
    int rewardsCount;

}
