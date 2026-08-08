package dev.matswuuu.scp.role.scp.scp106;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Data
public class SCP106Properties {

    @NotNull
    @DurationMin(seconds = 1)
    private Duration attackSpeed;
    @Min(1)
    private double damage;
    private double escapePlaces;
    @Min(1)
    private double escapeRadius;
    @Min(1)
    private double fatalDamage;
    @Min(1)
    private double minHealthThreshold;
    @Min(1)
    private int updateIntervalTicks;

}
