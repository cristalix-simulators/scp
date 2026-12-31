package dev.matswuuu.scp.match;

import dev.matswuuu.scp.map.GameMapData;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.UUID;

@Builder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MatchData {

    public static final String SEQUENCE_NAME = "matches_sequence";

    long id;
    UUID arenaId;
    String realm;
    String version;
    GameMapData mapData;
    Map<UUID, MatchPlayerData> players;
    WarheadState warheadState;
    long startTime;
    long endTime;

    public long getDuration() {
        return endTime - startTime;
    }

    public enum WarheadState {
        DISABLED,
        ACTIVATED,
        DETONATED
    }

}
