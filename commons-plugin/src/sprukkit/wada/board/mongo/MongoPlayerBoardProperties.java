package dev.matswuuu.sprukkit.wada.board.mongo;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class MongoPlayerBoardProperties {

    String collectionName;
    String sortingKey;
    List<Column> columns;

    @FieldDefaults(level = AccessLevel.PRIVATE)
    @Data
    public static class Column {

        String format;

    }

}
