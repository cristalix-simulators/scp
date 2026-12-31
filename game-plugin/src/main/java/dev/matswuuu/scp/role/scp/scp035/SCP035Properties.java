package dev.matswuuu.scp.role.scp.scp035;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

@Data
public class SCP035Properties {

    @NotNull
    @DurationMin(seconds = 1)
    private Duration markerDuration;
    @NotEmpty
    private Map<SCP035MarkerColor, Set<String>> markers;

    @Min(1)
    private int damage;
    private double vignetteAlpha;
    private double vignetteDurationSeconds;
    @Min(1)
    private int markerHideDistance;
    @Min(1)
    private int updateIntervalTicks;
    private Set<String> spawnLocationsRoles;

}
