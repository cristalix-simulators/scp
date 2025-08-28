package dev.matswuuu.scp.plugin.match;

import dev.matswuuu.scp.plugin.map.GameMapData;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Map;
import java.util.UUID;

@Document("${MATCHES_COLLECTION:matches}")
@Builder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MatchData {

    @Transient
    public static final String SEQUENCE_NAME = "matches_sequence";

    @Field("_id")
    @Id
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
