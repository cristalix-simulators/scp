package dev.matswuuu.multiarena.event.queue;

import dev.matswuuu.multiarena.data.queue.QueueProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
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
