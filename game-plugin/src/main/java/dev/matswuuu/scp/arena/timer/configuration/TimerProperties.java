package dev.matswuuu.scp.arena.timer.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Duration;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimerProperties {

    Duration waitingTime;
    double speedMultiplier;

}
