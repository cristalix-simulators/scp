package dev.matswuuu.scp.lobby.plugin.item.configuration.consumable;

import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.Duration;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class ConsumableItemDefinition extends ItemDefinition {

    @Builder.Default
    Duration usageDuration = Duration.ZERO;
    @Builder.Default
    Duration actionDuration = Duration.ZERO;

}
