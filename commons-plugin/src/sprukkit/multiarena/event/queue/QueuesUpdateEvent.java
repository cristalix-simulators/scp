package dev.matswuuu.sprukkit.multiarena.event.queue;

import dev.matswuuu.sprukkit.multiarena.data.queue.QueueData;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import ru.cristalix.core.network.CorePackage;

import java.util.Collection;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@RequiredArgsConstructor
public class QueuesUpdateEvent extends CorePackage {

    Collection<QueueData> queues;
    Action action;

    public enum Action {
        JOIN,
        LEAVE
    }

}
