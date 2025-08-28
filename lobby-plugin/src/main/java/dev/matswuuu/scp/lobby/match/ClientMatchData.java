package dev.matswuuu.scp.lobby.match;

import dev.matswuuu.scp.plugin.map.GameMapData;
import dev.matswuuu.scp.plugin.match.MatchData;
import dev.matswuuu.scp.plugin.match.MatchPlayerData;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.UUID;

@Builder
@Value
public class ClientMatchData {

    GameMapData mapData;
    UUID arenaId;
    Map<UUID, MatchPlayerData> players;
    MatchData.WarheadState warheadState;
    long startTime;

    Map<String, Integer> groupMap;
    Map<String, String> playerRoleMap;

}
