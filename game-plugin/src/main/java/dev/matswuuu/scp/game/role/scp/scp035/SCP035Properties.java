package dev.matswuuu.scp.game.role.scp.scp035;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

@ConfigurationProperties("scp.role.scp035")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SCP035Properties {

    Duration markerDuration;
    Map<SCP035MarkerColor, Set<String>> markers;

}
