package dev.matswuuu.scp.admin;

import lombok.Builder;
import lombok.Data;
import lombok.Value;

@Builder
@Data
public class RoleData {

    private String roleGroup;
    private String roleName;
    private int wins;
    private int loses;
    private int draws;
    private int quits;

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
