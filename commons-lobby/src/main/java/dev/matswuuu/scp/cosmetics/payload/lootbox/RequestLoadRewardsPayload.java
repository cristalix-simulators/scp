package dev.matswuuu.scp.cosmetics.payload.lootbox;

import dev.matswuuu.scp.cosmetics.configuration.LootBoxReward;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class RequestLoadRewardsPayload {

    String id;
    int loadedCount;

}
