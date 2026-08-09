package dev.matswuuu.scp.player.rejoin;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Duration;

@Data
public class RejoinConfig {

    private Duration rejoinTime = Duration.ofMinutes(5);

}
