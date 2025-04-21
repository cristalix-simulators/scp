package dev.matswuuu.scp.plugin.item.configuration.weapon.gun;

import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.Duration;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractGunDefinition extends ItemDefinition {

    @Builder.Default
    double maxDistance = 32;
    Duration rechargeDuration;
    Duration shootCooldown;
    int bulletsCapacity;
    @Builder.Default
    double bulletRadius = 0.1;
    String bulletType;

}
