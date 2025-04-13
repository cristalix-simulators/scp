package dev.matswuuu.scp.lobby.plugin.item.configuration.consumable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HealingItemDefinition extends ConsumableItemDefinition {

    int healthRegeneration;
    int staminaRegeneration;

}
