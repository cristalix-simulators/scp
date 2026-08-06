package dev.matswuuu.scp.player.rejoin;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Duration;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RejoinProperties {

    Duration rejoinTime;

}
