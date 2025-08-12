package dev.matswuuu.scp.admin;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class RoleData {

    String roleGroup;
    String roleName;
    int wins;
    int loses;
    int draws;
    int quits;

    public int getTotalGames() {
        return wins + loses + draws + quits;
    }

    public double getWinRate() {
        if (wins == 0) return 0;
        if (loses == 0) return 1;
        return (double) wins / (wins + loses);
    }

    public double getLoseRate() {
        if (loses == 0) return 0;
        if (wins == 0) return 1;
        return 1 - getWinRate();
    }

}
