package dev.matswuuu.scp.lobby.plugin.item.configuration.weapon;

import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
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
public class GunDefinition extends ItemDefinition {

    int damage;
    Duration rechargeDuration;
    Duration shootCooldown;
    int bulletsCapacity;
    String bulletType;

}
