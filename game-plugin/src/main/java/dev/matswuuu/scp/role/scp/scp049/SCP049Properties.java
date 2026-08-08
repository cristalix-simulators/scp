package dev.matswuuu.scp.role.scp.scp049;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Data
public class SCP049Properties {

    @NotNull
    @DurationMin(seconds = 1)
    private Duration reviveDuration;
    @Min(1)
    private int updateIntervalTicks;

}
