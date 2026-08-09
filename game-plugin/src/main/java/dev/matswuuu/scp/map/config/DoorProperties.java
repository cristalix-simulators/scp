package dev.matswuuu.scp.map.config;

import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DoorProperties {

    @NotNull
    @DurationMin(millis = 1)
    private Duration openDelay;
    @NotNull
    @DurationMin(millis = 1)
    private Duration cooldown;

}
