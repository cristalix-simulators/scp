package dev.matswuuu.scp.plugin.item.configuration.consumable;

import dev.matswuuu.scp.plugin.player.PlayerState;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HealingItemDefinition extends ConsumableItemDefinition {

    int healthRegeneration;
    double staminaRegeneration;
    int instantHealthRegeneration;
    double instantStaminaRegeneration;
    @Builder.Default
    Set<PlayerState> removeEffects = EnumSet.noneOf(PlayerState.class);

}
