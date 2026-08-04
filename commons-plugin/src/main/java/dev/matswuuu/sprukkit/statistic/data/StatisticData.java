package dev.matswuuu.sprukkit.statistic.data;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Document("${STATISTICS_COLLECTION:statistics}")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StatisticData {

    @Id
    String id;

    @Indexed
    UUID uniqueId;
    @Indexed
    LocalDateTime date;
    @Indexed
    String key;
    double value;

}
