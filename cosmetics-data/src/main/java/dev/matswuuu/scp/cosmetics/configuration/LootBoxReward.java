package dev.matswuuu.scp.cosmetics.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class LootBoxReward {

    String id;
    double probability;

    CosmeticsProperties itemProperties;

}
