package dev.matswuuu.sprukkit.wada.board.configuration;

import dev.matswuuu.sprukkit.wada.WorldObjectProperties;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class BoardProperties extends WorldObjectProperties {

    String title;
    List<ColumnProperties> columns;

    boolean enableSelfContent = true;
    int limit;
    Duration updatePeriod;
    Duration dataPeriod = Duration.ZERO;
    Set<UUID> hiddenPlayers = Set.of();

    @FieldDefaults(level = AccessLevel.PRIVATE)
    @Data
    public static class ColumnProperties {

        String name;
        int size;

    }

}
