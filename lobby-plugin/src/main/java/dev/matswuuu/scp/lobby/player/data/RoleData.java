package dev.matswuuu.scp.lobby.player.data;

import dev.matswuuu.scp.plugin.entity.match.MatchResult;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleData {

    Map<MatchResult, Integer> games = new EnumMap<>(MatchResult.class);

    @NonFinal
    long lastMatchId = -1;

    public void addResult(MatchResult matchResult) {
        games.merge(matchResult, 1, Integer::sum);
    }

    public int getTotalGames() {
        return games.size();
    }

    public int getWins() {
        return games.getOrDefault(MatchResult.WIN, 0);
    }

    public int getLoses() {
        return games.getOrDefault(MatchResult.LOSE, 0);
    }

    public int getDraws() {
        return games.getOrDefault(MatchResult.DRAW, 0);
    }

    public int getQuits() {
        return games.getOrDefault(MatchResult.QUIT, 0);
    }

    public double getWinrate() {
        var wins = (double) getWins();
        var loses = (double) getLoses();
        if (wins == 0) return 0;
        if (loses == 0) return 1;
        return wins / (wins + loses);
    }

}
