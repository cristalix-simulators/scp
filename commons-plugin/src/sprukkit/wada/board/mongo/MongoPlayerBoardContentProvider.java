package dev.matswuuu.sprukkit.wada.board.mongo;

import dev.matswuuu.sprukkit.pattern.FormattingService;
import dev.matswuuu.sprukkit.statistic.LeaderboardEntry;
import dev.matswuuu.sprukkit.statistic.SearchOptions;
import dev.matswuuu.sprukkit.statistic.StatisticService;
import dev.matswuuu.sprukkit.wada.board.BoardContentProvider;
import dev.matswuuu.sprukkit.wada.board.SprukkitBoard;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MongoPlayerBoardContentProvider implements BoardContentProvider {

    MongoPlayerBoardConfiguration configuration;
    FormattingService formattingService;
    IPermissionService permissionService;
    StatisticService statisticService;

    @Override
    public @NotNull CompletableFuture<List<String[]>> getBoardContent(@NotNull SprukkitBoard board) {
        var mongoProperties = configuration.getBoards().get(board.getKey());
        var dataPeriod = board.getDataPeriod();
        var path = mongoProperties.getSortingKey();
        var hiddenPlayers = board.getHiddenPlayers();
        var limit = board.getLimit();

        List<LeaderboardEntry> entries;
        if (dataPeriod.isPositive()) {
            var options = new SearchOptions()
                    .key("key")
                    .keyValue(path)
                    .period(dataPeriod)
                    .hiddenPlayers(hiddenPlayers);
            entries = statisticService.getLeaderboard(options, limit).collectList().block();
        } else {
            var options = new SearchOptions()
                    .hiddenPlayers(hiddenPlayers);
            var collectionName = mongoProperties.getCollectionName();
            entries = statisticService.getLeaderboard(collectionName, path, options, limit).collectList().block();
        }

        var documentMap = new LinkedHashMap<UUID, Document>();
        for (var entry : entries) {
            var document = new Document();
            document.put("value", entry.getTotal());
            documentMap.put(entry.getUniqueId(), document);
        }
        var ids = new ArrayList<>(documentMap.sequencedKeySet());

        return update(mongoProperties, ids, documentMap);
    }

    private CompletableFuture<List<String[]>> update(MongoPlayerBoardProperties mongoProperties,
                                                     List<UUID> ids,
                                                     Map<UUID, Document> map) {
        return permissionService.getPermissionContextList(ids).thenApply(contexts -> {
            var content = new ArrayList<String[]>();
            for (var context : contexts) {
                if (context == null) continue;

                var playerId = context.getId();
                var variables = Map.of(
                        "document", map.get(playerId),
                        "permissionContext", context
                );
                var line = new ArrayList<String>();
                for (var column : mongoProperties.getColumns()) {
                    var format = column.getFormat();
                    var formatted = formattingService.format(format, variables);
                    line.add(formatted);
                }
                content.add(line.toArray(new String[0]));
            }
            return content;
        });
    }

}
