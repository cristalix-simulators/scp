package dev.matswuuu.scp.plugin.entity.match;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Map;
import java.util.UUID;

@Document
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MatchData {

    @Id
    long id;
    String realm;
    String commit;
    Map<UUID, MatchPlayerData> players;
    long startTime;
    long endTime;

    public long getDuration() {
        return endTime - startTime;
    }

}
