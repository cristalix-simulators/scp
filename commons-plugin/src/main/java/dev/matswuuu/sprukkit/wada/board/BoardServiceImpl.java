package dev.matswuuu.sprukkit.wada.board;

import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.wada.WadaConfiguration;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.board.data.Board;
import gg.cristalix.wada.component.board.data.BoardColumn;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BoardServiceImpl implements BoardService {

    Set<SprukkitBoard> boards = new HashSet<>();
    Wada wada;
    WadaConfiguration wadaConfiguration;
    BoardContentProvider contentProvider;
    BoardSelfContentProvider selfContentProvider;
    GameWorldService gameWorldService;

    @PostConstruct
    public void init() {
        for (var boardProperties : wadaConfiguration.getBoards()) {
            var columns = boardProperties.getColumns().stream()
                    .map(columnProperties ->
                            BoardColumn.builder()
                                    .name(columnProperties.getName())
                                    .size(columnProperties.getSize())
                                    .build()
                    )
                    .toList();

            var location = gameWorldService.getUniquePointLocation(boardProperties.getLocation());
            var wadaBoard = Board.builder()
                    .location(location)
                    .key(boardProperties.getKey())
                    .visibleWhenEmpty(boardProperties.isVisibleWhenEmpty())
                    .metadata(boardProperties.getMetadata())
                    .title(boardProperties.getTitle())
                    .location(location)
                    .columns(columns)
                    .build();
            wada.getBoardManager().add(wadaBoard);

            var board = SprukkitBoard.builder()
                    .board(wadaBoard)
                    .enableSelfContent(boardProperties.isEnableSelfContent())
                    .limit(boardProperties.getLimit())
                    .millisUpdate(boardProperties.getUpdatePeriod().toMillis())
                    .dataPeriod(boardProperties.getDataPeriod())
                    .hiddenPlayers(boardProperties.getHiddenPlayers())
                    .build();
            boards.add(board);
        }
    }

    private void updateBoard(SprukkitBoard board, boolean forceUpdate) {
        contentProvider.getBoardContent(board).thenAccept(content -> {
            board.updateContent(content);
            wada.getBoardManager().updateContent(board.getBoard());

            board.getSelfContentCache().clear();
            board.getSelfContentSent().clear();
            for (var player : Bukkit.getOnlinePlayers()) {
                updateSelfContent(player, forceUpdate);
            }

            log.info("Board '{}' was updated", board.getBoard().getTitle());
        }).exceptionally(e -> {
            log.error("Error during updating board", e);
            return null;
        });
    }

    @Override
    public void updateBoards(boolean forceUpdate) {
        var current = System.currentTimeMillis();
        for (var board : boards) {
            if (!forceUpdate && board.getNextUpdate() > current) continue;
            updateBoard(board, forceUpdate);
            board.setNextUpdate(current + board.getMillisUpdate());
        }
    }

    @Async
    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.MINUTES)
    @Override
    public void updateBoards() {
        updateBoards(false);
    }

    private void updateSelfContent(Player player, SprukkitBoard board, BoardEntry entry) {
        var wadaBoard = board.getBoard();
        var index = entry.rank();
        var content = entry.content();

        var viewing = wadaBoard.getWhoView().contains(player);
        if (viewing) {
            board.getSelfContentSent().add(player.getUniqueId());
            wada.getBoardManager().sendSelfContent(wadaBoard, player, index, content);
        }
    }

    @Async
    @Override
    public void updateSelfContent(Player player, boolean forceUpdate) {
        for (var board : boards) {
            if (!board.isEnableSelfContent()) continue;

            var playerId = player.getUniqueId();
            var updating = board.getUpdatingContent().contains(playerId);
            var sent = board.getSelfContentSent().contains(playerId);
            if (updating || sent) continue;

            var entry = board.getSelfContentCache().get(playerId);
            if (entry == null || forceUpdate) {
                board.getUpdatingContent().add(playerId);
                selfContentProvider.getBoardEntry(board, player).thenAccept(content -> {
                    if (content == null) return;
                    board.getUpdatingContent().remove(playerId);
                    board.getSelfContentCache().put(playerId, content);
                    updateSelfContent(player, board, content);
                }).exceptionally(e -> {
                    log.error("Error during updating self content for board {}, player {}",
                            board.getKey(), playerId, e);
                    return null;
                });
            } else {
                updateSelfContent(player, board, entry);
            }
        }
    }

    @Override
    public void removeSelfContent(Player player) {
        var playerId = player.getUniqueId();
        for (var board : boards) {
            board.getSelfContentSent().remove(playerId);
            board.getUpdatingContent().remove(playerId);
        }
    }

}
