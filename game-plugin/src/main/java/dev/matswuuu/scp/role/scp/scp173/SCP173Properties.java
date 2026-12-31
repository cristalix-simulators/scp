package dev.matswuuu.scp.role.scp.scp173;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Data
public class SCP173Properties {

    @Min(1)
    private int blinkRadius;
    @Min(1)
    private int blinkPeriodTicks;
    @NotNull
    @DurationMin(seconds = 1)
    private Duration blinkTime;
    private double damageRadius;
    @Min(1)
    private int updateIntervalTicks;

}
