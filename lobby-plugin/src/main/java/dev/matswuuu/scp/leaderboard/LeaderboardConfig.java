package dev.matswuuu.scp.leaderboard;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.Set;

@Data
public class LeaderboardConfig {

    @NotEmpty
    private Set<LeaderboardDefinition> leaderboards;

}
