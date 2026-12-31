package dev.matswuuu.scp.player.data;

import dev.matswuuu.scp.match.MatchResult;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.EnumMap;
import java.util.Map;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleData {

    Map<MatchResult, Integer> games = new EnumMap<>(MatchResult.class);
    long lastMatchId = -1;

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

    public int getTotalGames() {
        return games.values().stream().mapToInt(Integer::intValue).sum();
    }

    public double getWinrate() {
        var wins = (double) getWins();
        var loses = (double) getLoses();
        if (wins == 0 && loses == 0) return 0.5;
        if (loses == 0) return 1;
        if (wins == 0) return 0;
        return wins / (wins + loses);
    }

    public RoleData merge(RoleData other) {
        other.games.forEach((result, count) -> this.games.merge(result, count, Integer::sum));
        this.lastMatchId = Math.max(this.lastMatchId, other.lastMatchId);
        return this;
    }

}
