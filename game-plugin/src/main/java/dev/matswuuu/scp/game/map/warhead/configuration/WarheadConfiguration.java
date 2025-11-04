package dev.matswuuu.scp.game.map.warhead.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Set;

@ConfigurationProperties("scp.warhead")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WarheadConfiguration {

    Duration autoStartTime;
    Duration detonationDuration;
    Set<String> killingZones;

}
