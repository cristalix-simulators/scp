package dev.matswuuu.scp.cosmetics.payload.lootbox;

import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class OpenCosmeticsLootBoxMenuPayload {

    Map<Integer, Double> priceMap;
    double discount;
    int rewardsCount;

}
