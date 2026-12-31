package dev.matswuuu.scp.arena.timer.configuration;

import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Data
public class TimerConfig {

    @DurationMin(seconds = 1)
    private Duration waitingTime;
    private double speedMultiplier;

}
