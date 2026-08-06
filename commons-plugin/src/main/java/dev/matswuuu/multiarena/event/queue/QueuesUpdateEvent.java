package dev.matswuuu.multiarena.event.queue;

import dev.matswuuu.multiarena.data.queue.QueueData;
import lombok.*;
import lombok.experimental.FieldDefaults;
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
