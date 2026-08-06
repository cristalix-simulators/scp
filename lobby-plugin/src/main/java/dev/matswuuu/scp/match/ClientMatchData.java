package dev.matswuuu.scp.match;

import dev.matswuuu.scp.map.GameMapData;
import dev.matswuuu.scp.match.MatchData;
import dev.matswuuu.scp.match.MatchPlayerData;
import lombok.Builder;
import lombok.Value;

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
