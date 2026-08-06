package dev.matswuuu.scp.item.config.weapon.gun;

import lombok.Data;

import java.time.Duration;

@Data
public class MicroHIDDefinition extends AbstractGunDefinition {

    private int damage;
    private Duration preparingTime;
    private Duration shootingTime;
    private Duration stoppingTime;
    private int damageReduction;

}
