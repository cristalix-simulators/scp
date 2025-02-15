package dev.matswuuu.scp.lobby.plugin.entity.match;

import lombok.Value;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

@Document
@Value
public class MatchData {

    @Id
    long id;
    Map<UUID, MatchPlayerData> players;
    long startTime;
    long endTime;

    public long getDuration() {
        return endTime - startTime;
    }

}
