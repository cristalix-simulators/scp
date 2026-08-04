package dev.matswuuu.sprukkit.wada.board.mongo;

import dev.matswuuu.sprukkit.pattern.FormattingService;
import dev.matswuuu.sprukkit.statistic.LeaderboardEntry;
import dev.matswuuu.sprukkit.statistic.SearchOptions;
import dev.matswuuu.sprukkit.statistic.StatisticService;
import dev.matswuuu.sprukkit.wada.board.BoardEntry;
import dev.matswuuu.sprukkit.wada.board.BoardSelfContentProvider;
import dev.matswuuu.sprukkit.wada.board.SprukkitBoard;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import reactor.core.publisher.Mono;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MongoPlayerBoardSelfContentProvider implements BoardSelfContentProvider {

    MongoPlayerBoardConfiguration configuration;
    StatisticService statisticService;
    FormattingService formattingService;
    IPermissionService permissionService;

    @Override
    public @NotNull CompletableFuture<BoardEntry> getBoardEntry(@NotNull SprukkitBoard board,
                                                                @NotNull Player player) {
        var mongoProperties = configuration.getBoards().get(board.getKey());
        var playerId = player.getUniqueId();

        var dataPeriod = board.getDataPeriod();
        var path = mongoProperties.getSortingKey();

        Mono<LeaderboardEntry> entry;
        if (dataPeriod.isPositive()) {
            var options = new SearchOptions()
                    .key("key")
                    .keyValue(path)
                    .period(dataPeriod);
            entry = statisticService.getLeaderboardEntry(options, playerId);
        } else {
            var collectionName = mongoProperties.getCollectionName();
            entry = statisticService.getLeaderboardEntry(collectionName, path, playerId);
        }

        return entry.toFuture().thenCompose(e -> {
            var rank = e == null ? -1 : e.getRank();
            var document = new Document();
            document.put("value", e == null ? 0 : e.getTotal());
            return update(playerId, document, rank, mongoProperties);
        });
    }

    private CompletableFuture<BoardEntry> update(UUID playerId,
                                                 Document document,
                                                 int rank,
                                                 MongoPlayerBoardProperties mongoProperties) {
        return permissionService.getPermissionContext(playerId).thenApply(context -> {
            var variables = Map.of(
                    "document", document,
                    "permissionContext", context
            );

            var line = new ArrayList<String>();
            for (var column : mongoProperties.getColumns()) {
                var format = column.getFormat();
                var formatted = formattingService.format(format, variables);
                line.add(formatted);
            }
            return new BoardEntry(rank, line.toArray(String[]::new));
        });
    }

}
