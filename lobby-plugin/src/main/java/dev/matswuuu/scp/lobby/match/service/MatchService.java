package dev.matswuuu.scp.lobby.match.service;

import de.qaware.tools.collectioncacheableforspring.CollectionCacheable;
import dev.matswuuu.scp.lobby.match.repository.MatchRepository;
import dev.matswuuu.scp.lobby.player.LobbyPlayerService;
import dev.matswuuu.scp.lobby.player.data.RoleData;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.plugin.match.MatchData;
import dev.matswuuu.scp.plugin.match.MatchPlayerData;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.statistic.StatisticService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MatchService {

    GamePlayerService gamePlayerService;
    LobbyPlayerService playerService;
    MatchRepository matchRepository;

    private void updatePlayerData(SCPGamePlayer gamePlayer,
                                  long matchId,
                                  MatchPlayerData playerData) {
        gamePlayer.getMatches().add(matchId);
        var result = playerData.result();

        for (var e : playerData.statistics().entrySet()) {
            playerService.addStatistics(gamePlayer, e.getKey(), e.getValue());
        }

        playerService.addStatistics(gamePlayer, StatisticsKey.GAMES, 1L);
        switch (result) {
            case WIN, DRAW -> playerService.addStatistics(gamePlayer, StatisticsKey.WINS, 1L);
            case LOSE, QUIT -> playerService.addStatistics(gamePlayer, StatisticsKey.LOSES, 1L);
        }

        var roleDataMap = gamePlayer.getRoleDataMap();
        for (var role : playerData.roles()) {
            var roleData = roleDataMap.computeIfAbsent(role, _ -> new RoleData());
            roleData.setLastMatchId(matchId);
            roleData.addResult(result);
        }
    }

    @CollectionCacheable(cacheNames = "matches")
    public List<MatchData> getMatchesById(Iterable<Long> ids) {
        return matchRepository.findAllById(ids);
    }

    @CachePut(cacheNames = "matches", key = "#matchData.id")
    public MatchData save(MatchData matchData) {
        var matchId = matchData.getId();
        for (var playerData : matchData.getPlayers().values()) {
            gamePlayerService.<SCPGamePlayer>updatePlayer(playerData.id(),
                    gamePlayer -> updatePlayerData(gamePlayer, matchId, playerData));
        }

        return matchRepository.save(matchData);
    }

    public long getNextId() {
        return matchRepository.count();
    }

}
