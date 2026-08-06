package dev.matswuuu.scp.role.scp.scp035;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCP035Properties {

    Duration markerDuration;
    Map<SCP035MarkerColor, Set<String>> markers;

}
