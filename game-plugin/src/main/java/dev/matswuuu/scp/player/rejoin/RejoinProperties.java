package dev.matswuuu.scp.player.rejoin;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("scp.rejoin")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class RejoinProperties {

    Duration rejoinTime;

}
