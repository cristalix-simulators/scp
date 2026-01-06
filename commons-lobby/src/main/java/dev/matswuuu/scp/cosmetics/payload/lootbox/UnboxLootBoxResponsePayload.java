package dev.matswuuu.scp.cosmetics.payload.lootbox;

import dev.matswuuu.scp.cosmetics.configuration.LootBoxReward;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UnboxLootBoxResponsePayload {

    String errorMessage;
    List<LootBoxReward> rewards;

    @Setter
    @NonFinal
    int balance;

    public UnboxLootBoxResponsePayload(List<LootBoxReward> rewards) {
        this.rewards = rewards;
        this.errorMessage = null;
    }

    public UnboxLootBoxResponsePayload(String errorMessage) {
        this.errorMessage = errorMessage;
        this.rewards = null;
    }

}
