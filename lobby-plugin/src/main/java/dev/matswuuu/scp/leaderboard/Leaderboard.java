package dev.matswuuu.scp.leaderboard;

import gg.cristalix.wada.component.board.data.Board;
import lombok.Builder;
import lombok.Data;
import ru.cristalix.core.statistic.StatisticPeriod;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Builder
@Data
public class Leaderboard {

    private final Set<UUID> hiddenPlayers;
    private final Duration updateInterval;
    private final StatisticPeriod statisticPeriod;
    private final String criterion;
    private final int entriesLimit;
    private final LeaderboardFormat format;
    private final Board board;

    @Builder.Default
    private Map<UUID, Long> playerRanks = Collections.emptyMap();
    private long nextUpdate;

    public boolean shouldUpdate() {
        return System.currentTimeMillis() >= nextUpdate;
    }

    public long getPlayerRank(UUID playerId) {
        return playerRanks.getOrDefault(playerId, -1L);
    }

}
