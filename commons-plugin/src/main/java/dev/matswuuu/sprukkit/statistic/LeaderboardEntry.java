package dev.matswuuu.sprukkit.statistic;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class LeaderboardEntry {

    @Field("_id")
    UUID uniqueId;
    double total;
    int rank;

}