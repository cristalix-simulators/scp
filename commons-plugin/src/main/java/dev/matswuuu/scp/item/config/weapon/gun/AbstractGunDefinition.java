package dev.matswuuu.scp.item.config.weapon.gun;

import dev.matswuuu.scp.item.config.ItemDefinition;
import lombok.Data;

import java.time.Duration;

@Data
public abstract class AbstractGunDefinition extends ItemDefinition {

    private double maxDistance = 32;
    private Duration rechargeDuration;
    private Duration shootCooldown;
    private int bulletsCapacity;
    private double bulletRadius = 0.1;
    private String bulletType;

}
