package dev.matswuuu.scp.role.scp.scp096;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Data
public class SCP096Properties {

    @Min(1)
    private int rageDistance;
    @NotNull
    @DurationMin(seconds = 1)
    private Duration rageDuration;
    @NotNull
    @DurationMin(seconds = 1)
    private Duration rageCooldown;
    private float rageSpeed;
    @NotNull
    @DurationMin(seconds = 1)
    private Duration rageAnimationDuration;
    @Min(1)
    private int updateIntervalTicks;

}
