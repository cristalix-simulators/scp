package dev.matswuuu.multiarena.data.queue;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Jacksonized
@SuperBuilder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QueueData {

    String id;
    Set<UUID> players;
    QueueProperties queueProperties;

    public QueueData(String id, QueueProperties queueProperties) {
        this.id = id;
        this.players = new HashSet<>();
        this.queueProperties = queueProperties;
    }

}
