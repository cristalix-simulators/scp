package dev.matswuuu.scp.lobby.plugin.item.configuration.weapon.grenade;

import dev.matswuuu.scp.lobby.plugin.item.configuration.ItemDefinition;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Particle;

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
    long explosionTime = TimeUnit.SECONDS.toMillis(3);

}
