package dev.matswuuu.scp.plugin.item.configuration.weapon.grenade;

import dev.matswuuu.scp.plugin.item.configuration.ItemDefinition;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.bukkit.Particle;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class GrenadeDefinition extends ItemDefinition {

    double radius;
    Particle explosionParticle;
    int particleCount;
    @Builder.Default
    double speedMultiplier = 1;
    @Builder.Default
    Duration explosionTime = Duration.ofSeconds(3);

}
