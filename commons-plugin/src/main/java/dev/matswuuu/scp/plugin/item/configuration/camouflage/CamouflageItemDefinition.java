package dev.matswuuu.scp.plugin.item.configuration.camouflage;

import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.time.Duration;
import java.util.List;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CamouflageItemDefinition extends ItemDefinition {

    Duration actionDuration;
    Duration cooldown;
    List<String> roles;

}
