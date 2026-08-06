package dev.matswuuu.scp.arena.timer.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Data
public class TimerProperties {

    @DurationMin(seconds = 1)
    private Duration waitingTime;
    private double speedMultiplier;

}
