package dev.matswuuu.scp.lobby.plugin.entity.player;

import dev.matswuuu.scp.plugin.entity.match.MatchResult;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleData {

    Map<MatchResult, Integer> games = new HashMap<>();

    @NonFinal
    long lastMatchId = -1;

    public void addResult(MatchResult matchResult) {
        games.merge(matchResult, 1, Integer::sum);
    }

    public double getWinRate() {
        var wins = (double) games.getOrDefault(MatchResult.WIN, 0);
        var loses = (double) games.getOrDefault(MatchResult.LOSE, 0);
        return wins / loses;
    }

}
