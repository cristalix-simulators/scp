package dev.matswuuu.scp.leaderboard;

import dev.matswuuu.config.ConfigSupplier;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.world.IWorldObjectManager;
import gg.cristalix.wada.component.board.data.Board;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.data.IPlayerDataService;
import ru.cristalix.core.database.document.IDocument;
import ru.cristalix.core.permissions.IPermissionContext;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.statistic.IPlayerStatisticService;
import ru.cristalix.core.statistic.MongoPlayerStatisticService;
import ru.cristalix.core.statistic.StatisticPeriod;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
public class LeaderboardService {

    private final Set<Leaderboard> leaderboards = new HashSet<>();
    private final IPermissionService permissionService;
    private final IPlayerStatisticService statisticService;

    public LeaderboardService(IPermissionService permissionService,
                              IPlayerDataService playerDataService,
                              ConfigSupplier<LeaderboardConfig> leaderboardConfig) {
        this.permissionService = permissionService;
        this.statisticService = new MongoPlayerStatisticService(playerDataService);
        CoreApi.get().registerService(IPlayerStatisticService.class, statisticService);

        addLeaderboards(leaderboardConfig.get());
        leaderboardConfig.onReload(this::removeLeaderboards, this::addLeaderboards);
    }

    private void addLeaderboards(LeaderboardConfig leaderboardConfig) {
        IWorldObjectManager worldObjectManager = Wada.get().getWorldObjectManager();
        for (LeaderboardDefinition leaderboardDefinition : leaderboardConfig.getLeaderboards()) {
            Board board = (Board) worldObjectManager.findObjectByKey(leaderboardDefinition.getBoardKey());
            if (board == null) {
                throw new IllegalStateException("Board not found for key %s".formatted(leaderboardDefinition.getBoardKey()));
            }

            Leaderboard leaderboard = Leaderboard.builder()
                    .hiddenPlayers(leaderboardDefinition.getHiddenPlayers())
                    .updateInterval(leaderboardDefinition.getUpdateInterval())
                    .statisticPeriod(leaderboardDefinition.getStatisticPeriod())
                    .criterion(leaderboardDefinition.getCriterion())
                    .entriesLimit(leaderboardDefinition.getEntriesLimit())
                    .format(leaderboardDefinition.getFormat())
                    .board(board)
                    .build();
            leaderboards.add(leaderboard);
        }
    }

    private void removeLeaderboards(LeaderboardConfig leaderboardConfig) {
        leaderboards.clear();
    }

    private String[] getContent(Leaderboard leaderboard,
                                IPermissionContext context,
                                IDocument document) {
        String criterion = leaderboard.getCriterion();
        LeaderboardFormat format = leaderboard.getFormat();
        Number value = document.get(criterion, Number.class);
        return new String[]{
                context.toDisplayName(),
                format.format(value)
        };
    }

    private CompletableFuture<List<String[]>> formatContent(Leaderboard leaderboard,
                                                            List<PlayerPlace> places) {
        List<UUID> playerIds = places.stream()
                .map(PlayerPlace::playerId)
                .toList();

        return permissionService.getPermissionContextList(playerIds)
                .thenApply(contexts -> {
                    if (contexts.size() != places.size()) {
                        throw new IllegalStateException(
                                "Context count does not match place count"
                        );
                    }

                    List<String[]> content = new ArrayList<>(contexts.size());
                    for (int i = 0; i < contexts.size(); i++) {
                        IPermissionContext context = contexts.get(i);
                        PlayerPlace playerPlace = places.get(i);
                        IDocument document = playerPlace.document();
                        content.add(getContent(leaderboard, context, document));
                    }
                    return content;
                });
    }

    private void updateSelfLeaderboard(Player player, Leaderboard leaderboard) {
        UUID playerId = player.getUniqueId();
        long rank = leaderboard.getPlayerRank(playerId);
        StatisticPeriod period = leaderboard.getStatisticPeriod();
        IDocument document = statisticService.requestCachedStatistic(playerId, period);
        if (document == null) return;

        permissionService.getPermissionContext(playerId)
                .thenAccept(context -> {
                    String[] content = getContent(leaderboard, context, document);
                    Wada.get().getBoardManager().sendSelfContent(leaderboard.getBoard(), player, (int) rank, content);
                })
                .exceptionally(e -> {
                    log.error("Failed to update leaderboard", e);
                    return null;
                });
    }

    private void updateLeaderboard(Leaderboard leaderboard) {
        String criterion = leaderboard.getCriterion();
        int limit = leaderboard.getEntriesLimit();
        StatisticPeriod period = leaderboard.getStatisticPeriod();
        statisticService.requestRating(criterion, limit, period)
                .thenApply(result ->
                    result.entrySet().stream()
                            .map(e -> {
                                long rank = e.getKey();
                                IDocument document = e.getValue();
                                UUID playerId = document.getUUID("_id");
                                return new PlayerPlace(playerId, document, rank);
                            })
                            .filter(playerPlace -> !leaderboard.getHiddenPlayers().contains(playerPlace.playerId()))
                            .sorted(Comparator.comparingLong(PlayerPlace::rank))
                            .toList()
                )
                .thenCompose(places -> {
                    Map<UUID, Long> playerRanks = places.stream()
                            .collect(Collectors.toMap(PlayerPlace::playerId, PlayerPlace::rank));
                    leaderboard.setPlayerRanks(playerRanks);

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        updateSelfLeaderboard(player, leaderboard);
                    }

                    return formatContent(leaderboard, places);
                })
                .whenCompleteAsync((content, e) -> {
                    if (e != null) {
                        log.error("Failed to update leaderboard", e);
                        return;
                    }

                    Board board = leaderboard.getBoard();
                    board.clearContent();
                    content.forEach(board::addContent);
                    Wada.get().getBoardManager().updateContent(board);

                    log.info("Updated leaderboard '{}'", leaderboard.getBoard().getKey());
                }, MinecraftServer.SERVER::postToMainThread);
    }

    public Optional<Leaderboard> getLeaderboard(String id) {
        return leaderboards.stream()
                .filter(leaderboard -> leaderboard.getBoard().getKey().equals(id))
                .findFirst();
    }

    public void updateLeaderboards(boolean force) {
        for (Leaderboard leaderboard : leaderboards) {
            if (!force && !leaderboard.shouldUpdate()) continue;
            updateLeaderboard(leaderboard);
            leaderboard.setNextUpdate(System.currentTimeMillis() + leaderboard.getUpdateInterval().toMillis());
        }
    }

    public void updateSelfLeaderboards(Player player) {
        for (Leaderboard leaderboard : leaderboards) {
            updateSelfLeaderboard(player, leaderboard);
        }
    }

    public long getPlayerRank(UUID playerId, String leaderboardId) {
        Leaderboard leaderboard = getLeaderboard(leaderboardId)
                .orElseThrow(() -> new IllegalStateException("No leaderboard found with id: %s".formatted(leaderboardId)));
        return leaderboard.getPlayerRank(playerId);
    }

    private record PlayerPlace(UUID playerId, IDocument document, long rank) {

    }

}
