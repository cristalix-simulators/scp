package dev.matswuuu.scp.item.config.consumable;

import dev.matswuuu.scp.item.config.ItemDefinition;
import lombok.Data;

import java.time.Duration;

@Data
public abstract class ConsumableItemDefinition extends ItemDefinition {

    private Duration usageDuration = Duration.ZERO;
    private Duration actionDuration = Duration.ZERO;

}
