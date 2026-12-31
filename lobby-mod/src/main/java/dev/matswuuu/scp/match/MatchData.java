package dev.matswuuu.scp.match;

import dev.matswuuu.scp.map.GameMapData;
import lombok.Value;

import java.util.Map;
import java.util.UUID;

@Value
public class MatchData {

    GameMapData mapData;
    UUID arenaId;
    Map<UUID, MatchPlayerData> players;
    WarheadState warheadState;
    long startTime;

    Map<String, Integer> groupMap;
    Map<String, String> playerRoleMap;

    public enum WarheadState {
        DISABLED,
        ACTIVATED,
        DETONATED
    }

}
