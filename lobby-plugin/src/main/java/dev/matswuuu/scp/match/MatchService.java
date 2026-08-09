package dev.matswuuu.scp.match;

import dev.matswuuu.scp.database.MongoModule;
import dev.matswuuu.scp.match.packet.SaveMatchDataPackage;
import dev.matswuuu.scp.player.StatisticsKey;
import dev.matswuuu.scp.reward.WinRewardService;
import dev.matswuuu.scp.season.PendingStatistics;
import lombok.extern.slf4j.Slf4j;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Slf4j
public class MatchService {

    private final ISocketClient socketClient;
    private final MongoModule mongoModule;
    private final ObjectMapper objectMapper;
    private final PendingStatistics pendingStatistics;
    private final WinRewardService winRewardService;

    public MatchService(ISocketClient socketClient,
                        MongoModule mongoModule,
                        ObjectMapper objectMapper,
                        PendingStatistics pendingStatistics,
                        WinRewardService winRewardService) {
        this.socketClient = socketClient;
        this.mongoModule = mongoModule;
        this.objectMapper = objectMapper;
        this.pendingStatistics = pendingStatistics;
        this.winRewardService = winRewardService;

        socketClient.registerCapabilities(
                Capability.builder()
                        .className(SaveMatchDataPackage.class.getName())
                        .notification(true)
                        .build()
        );
        socketClient.addListener(SaveMatchDataPackage.class, (realmId, packet) -> {
            var matchData = packet.getMatchData();
            try {
                var json = objectMapper.writerFor(matchData.getClass()).writeValueAsString(matchData);
                var document = mongoModule.getC7xDatabase().createDocument().fromJson(json);
                mongoModule.getC7xDatabase()
                        .insert(mongoModule.getMatchCollection(), document)
                        .thenAccept(_ -> log.info("Saved match data '{}' from {}", matchData.getArenaId(), realmId.getRealmName()))
                        .exceptionally(error -> {
                            log.error("Failed to save match data '{}' from {}", matchData.getArenaId(), realmId.getRealmName(), error);
                            return null;
                        });
            } catch (Exception error) {
                log.error("Failed to save match data '{}' from {}", matchData.getArenaId(), realmId.getRealmName(), error);
            }

            addMatchStatistics(matchData);
        });
    }

    private void addMatchStatistics(MatchData matchData) {
        for (MatchPlayerData player : matchData.getPlayers().values()) {
            Map<StatisticsKey, Long> statistics = player.statistics();
            if (statistics == null) statistics = Map.of();
            long kills = statistics.getOrDefault(StatisticsKey.KILLS, 0L);
            long deaths = statistics.getOrDefault(StatisticsKey.DEATHS, 0L);

            pendingStatistics.add(player.id(), StatisticsKey.TOTAL_GAMES, 1);
            pendingStatistics.add(player.id(), StatisticsKey.SEASON_GAMES, 1);

            switch (player.result()) {
                case WIN -> {
                    pendingStatistics.add(player.id(), StatisticsKey.TOTAL_WINS, 1);
                    pendingStatistics.add(player.id(), StatisticsKey.SEASON_WINS, 1);
                    winRewardService.grant(player.id());
                }
                case LOSE -> {
                    pendingStatistics.add(player.id(), StatisticsKey.TOTAL_LOSES, 1);
                    pendingStatistics.add(player.id(), StatisticsKey.SEASON_LOSES, 1);
                }
                case null, default -> {
                }
            }

            pendingStatistics.add(player.id(), StatisticsKey.TOTAL_KILLS, kills);
            pendingStatistics.add(player.id(), StatisticsKey.SEASON_KILLS, kills);
            pendingStatistics.add(player.id(), StatisticsKey.TOTAL_DEATHS, deaths);
            pendingStatistics.add(player.id(), StatisticsKey.SEASON_DEATHS, deaths);
        }
    }

}
