package dev.matswuuu.scp.item.config.consumable;

import dev.matswuuu.scp.player.PlayerState;
import lombok.Data;

import java.util.EnumSet;
import java.util.Set;

@Data
public class HealingItemDefinition extends ConsumableItemDefinition {

    private int healthRegeneration;
    private double staminaRegeneration;
    private int instantHealthRegeneration;
    private double instantStaminaRegeneration;
    private Set<PlayerState> removeEffects = EnumSet.noneOf(PlayerState.class);

}
