package dev.matswuuu.scp.plugin.item.configuration.weapon.gun;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.time.Duration;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MicroHIDDefinition extends AbstractGunDefinition {

    int damage;
    Duration preparingTime;
    Duration shootingTime;
    Duration stoppingTime;
    int damageReduction;

}
