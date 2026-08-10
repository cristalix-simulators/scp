package dev.matswuuu.scp.match;

import dev.matswuuu.scp.database.MongoModule;
import dev.matswuuu.scp.match.packet.SaveMatchDataPackage;
import dev.matswuuu.scp.player.StatisticsKey;
import dev.matswuuu.scp.player.data.RoleData;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.reward.WinRewardService;
import dev.matswuuu.scp.season.PendingStatistics;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.cristalix.core.data.IPlayerDataService;
import ru.cristalix.core.data.event.PlayerDataLoadEvent;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
public class MatchService {

    private final AtomicLong matchIdCounter = new AtomicLong(System.currentTimeMillis());
    private final ConcurrentMap<UUID, PendingMatchData> pending = new ConcurrentHashMap<>();

    private final ISocketClient socketClient;
    private final MongoModule mongoModule;
    private final ObjectMapper objectMapper;
    private final PendingStatistics pendingStatistics;
    private final WinRewardService winRewardService;

    public MatchService(ISocketClient socketClient,
                        MongoModule mongoModule,
                        ObjectMapper objectMapper,
                        PendingStatistics pendingStatistics,
                        WinRewardService winRewardService,
                        IPlayerDataService playerDataService) {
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
            matchData.setId(matchIdCounter.incrementAndGet());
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
            applyMatchData(matchData);
        });

        playerDataService.subscribeToLoad(this::onPlayerDataLoad);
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

    private void applyMatchData(MatchData matchData) {
        for (MatchPlayerData player : matchData.getPlayers().values()) {
            PendingMatchData data = new PendingMatchData();
            data.addMatchId(matchData.getId());
            if (player.result() != null && player.roles() != null) {
                for (var role : player.roles()) {
                    var roleData = new RoleData();
                    roleData.setLastMatchId(matchData.getId());
                    roleData.getGames().merge(player.result(), 1, Integer::sum);
                    data.addRoleData(role, roleData);
                }
            }

            SCPGamePlayer gamePlayer = getOnlineGamePlayer(player.id());
            if (gamePlayer != null) {
                apply(gamePlayer, data);
            } else {
                pending.merge(player.id(), data, PendingMatchData::merge);
            }
        }
    }

    private void onPlayerDataLoad(PlayerDataLoadEvent event) {
        var data = pending.remove(event.getPlayer().getUniqueId());
        if (data == null) return;

        SCPGamePlayer gamePlayer = event.getPlayer().getBungeePlayer();
        if (gamePlayer == null) return;
        apply(gamePlayer, data);
    }

    private void apply(SCPGamePlayer gamePlayer, PendingMatchData data) {
        gamePlayer.getMatches().addAll(data.matchIds);
        data.roleData.forEach((role, roleData) -> {
            var current = gamePlayer.getRoleDataMap().computeIfAbsent(role, _ -> new RoleData());
            current.merge(roleData);
        });
    }

    private SCPGamePlayer getOnlineGamePlayer(UUID playerId) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline()) return null;
        return player.getBungeePlayer();
    }

    private static final class PendingMatchData {

        private final List<Long> matchIds = new ArrayList<>();
        private final Map<String, RoleData> roleData = new HashMap<>();

        private void addMatchId(long matchId) {
            matchIds.add(matchId);
        }

        private void addRoleData(String role, RoleData data) {
            roleData.merge(role, data, RoleData::merge);
        }

        private static PendingMatchData merge(PendingMatchData current, PendingMatchData other) {
            current.matchIds.addAll(other.matchIds);
            other.roleData.forEach((role, data) -> current.roleData.merge(role, data, RoleData::merge));
            return current;
        }
    }

}