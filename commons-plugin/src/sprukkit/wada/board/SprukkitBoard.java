package dev.matswuuu.sprukkit.wada.board;

import gg.cristalix.wada.component.board.data.Board;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.time.Duration;
import java.util.*;

@Builder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SprukkitBoard {

    Map<UUID, BoardEntry> selfContentCache = new HashMap<>();
    Set<UUID> selfContentSent = new HashSet<>();
    Set<UUID> updatingContent = new HashSet<>();
    Board board;
    boolean enableSelfContent;
    int limit;
    long millisUpdate;
    Duration dataPeriod;
    Set<UUID> hiddenPlayers;

    @NonFinal
    long nextUpdate;

    public String getKey() {
        return board.getKey();
    }

    public void updateContent(List<String[]> content) {
        board.clearContent();
        for (var line : content) {
            board.addContent(line);
        }
    }

}
