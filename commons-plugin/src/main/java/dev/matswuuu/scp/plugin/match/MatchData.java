package dev.matswuuu.scp.plugin.match;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Map;
import java.util.UUID;

@Document("${MATCHES_COLLECTION:matches}")
@Builder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MatchData {

    @Field("_id")
    @Id
    long id;
    String realm;
    String version;
    Map<UUID, MatchPlayerData> players;
    long startTime;
    long endTime;

    public long getDuration() {
        return endTime - startTime;
    }

}
