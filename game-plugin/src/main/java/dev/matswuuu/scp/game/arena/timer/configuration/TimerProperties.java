package dev.matswuuu.scp.game.arena.timer.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("scp.timer")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TimerProperties {

    Duration waitingTime;
    double speedMultiplier;

}
