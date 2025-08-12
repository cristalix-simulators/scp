package dev.matswuuu.scp.plugin.item.data.consumable;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class ConsumingItem {

    UUID playerId;
    int healthRegeneration;
    double staminaRegeneration;
    long activationTime;
    long removeTime;

}
