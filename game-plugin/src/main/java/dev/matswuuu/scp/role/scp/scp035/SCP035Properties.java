package dev.matswuuu.scp.role.scp.scp035;

import jakarta.validation.constraints.NotEmpty;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

@Data
public class SCP035Properties {

    @DurationMin(seconds = 1)
    private Duration markerDuration;
    @NotEmpty
    private Map<SCP035MarkerColor, Set<String>> markers;

}
