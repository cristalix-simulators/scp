package dev.matswuuu.scp.item.config.weapon.grenade;

import dev.matswuuu.scp.item.config.ItemDefinition;
import lombok.Data;
import org.bukkit.Particle;

import java.time.Duration;

@Data
public abstract class GrenadeDefinition extends ItemDefinition {

    private double radius;
    private Particle explosionParticle;
    private int particleCount;
    private double speedMultiplier = 1;
    private Duration explosionTime = Duration.ofSeconds(3);

}
