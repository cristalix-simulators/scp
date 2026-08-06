package dev.matswuuu.scp.leaderboard;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.cristalix.core.statistic.StatisticPeriod;

import java.time.Duration;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;

@Data
public class LeaderboardDefinition {

    private Set<UUID> hiddenPlayers = Collections.emptySet();
    @NotNull
    private StatisticPeriod statisticPeriod;
    @NotBlank
    private String criterion;
    @Min(1)
    private int entriesLimit;
    @NotNull
    private Duration updateInterval;
    private LeaderboardFormat format = LeaderboardFormat.RAW_NUMBER;
    @NotBlank
    private String boardKey;
    private boolean showSelfContent = true;

}
