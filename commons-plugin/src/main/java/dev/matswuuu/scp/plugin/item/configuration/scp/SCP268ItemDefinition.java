package dev.matswuuu.scp.plugin.item.configuration.scp;

import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.time.Duration;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class SCP268ItemDefinition extends ItemDefinition {

    Duration actionDuration;
    Duration cooldown;

}
