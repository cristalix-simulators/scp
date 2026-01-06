package dev.matswuuu.scp.cosmetics.payload.lootbox;

import dev.matswuuu.scp.cosmetics.configuration.LootBoxReward;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class UnboxLootBoxPayload {

    String lootBoxId;
    int amount;

}
