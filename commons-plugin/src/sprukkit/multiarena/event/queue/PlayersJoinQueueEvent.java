package dev.matswuuu.sprukkit.multiarena.event.queue;

import dev.matswuuu.sprukkit.multiarena.data.queue.QueueProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import ru.cristalix.core.network.CorePackage;

import java.util.Map;
import java.util.UUID;

@Builder
@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@RequiredArgsConstructor
public class PlayersJoinQueueEvent extends CorePackage {

    String queueId;
    QueueProperties queueProperties;
    Map<UUID, Map<String, String>> players;

}
