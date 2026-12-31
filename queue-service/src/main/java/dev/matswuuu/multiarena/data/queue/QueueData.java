package dev.matswuuu.multiarena.data.queue;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Jacksonized
@SuperBuilder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QueueData {

    String id;
    Set<UUID> players;
    Map<UUID, Map<String, String>> playerMetadata;
    QueueProperties queueProperties;

    public QueueData(String id, QueueProperties queueProperties) {
        this.id = id;
        this.players = new HashSet<>();
        this.playerMetadata = new HashMap<>();
        this.queueProperties = queueProperties;
    }

}
